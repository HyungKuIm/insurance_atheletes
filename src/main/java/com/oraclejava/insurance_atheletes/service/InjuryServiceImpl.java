package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.AthleteDetailView.InjuryHistory;
import com.oraclejava.insurance_atheletes.dto.InjuryDetailView;
import com.oraclejava.insurance_atheletes.dto.InjurySearchCondition;
import com.oraclejava.insurance_atheletes.dto.InjuryStatusSummary;
import com.oraclejava.insurance_atheletes.dto.RehabilitationForm;
import com.oraclejava.insurance_atheletes.entity.Hospitals;
import com.oraclejava.insurance_atheletes.entity.Injuries;
import com.oraclejava.insurance_atheletes.entity.InjuryStatus;
import com.oraclejava.insurance_atheletes.entity.RehabilitationRecords;
import com.oraclejava.insurance_atheletes.entity.RehabilitationStatus;
import com.oraclejava.insurance_atheletes.entity.Sport;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.repository.ClaimsRepository;
import com.oraclejava.insurance_atheletes.repository.HospitalsRepository;
import com.oraclejava.insurance_atheletes.repository.InjuriesRepository;
import com.oraclejava.insurance_atheletes.repository.RehabilitationRecordsRepository;
import com.oraclejava.insurance_atheletes.repository.SportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InjuryServiceImpl implements InjuryService {

    private final InjuriesRepository injuriesRepository;
    private final RehabilitationRecordsRepository rehabilitationRecordsRepository;
    private final ClaimsRepository claimsRepository;
    private final SportRepository sportRepository;
    private final HospitalsRepository hospitalsRepository;

    @Override
    public Page<InjuryHistory> searchInjuries(InjurySearchCondition condition) {
        // 정렬은 쿼리의 order by 로 고정
        PageRequest pageable = PageRequest.of(Math.max(condition.getPage(), 1) - 1, PAGE_SIZE);
        Page<Injuries> injuries = injuriesRepository.search(condition.getStatus(), condition.getAccidentType(),
                condition.getSportId(), condition.getKeywordOrNull(), pageable);

        // 현재 페이지 부상들의 재활 기록을 쿼리 1번으로 조회 (N+1 방지, 최근 치료 순서 유지)
        List<Long> ids = injuries.map(Injuries::getInjuryId).getContent();
        Map<Long, List<RehabilitationRecords>> rehabByInjury = ids.isEmpty() ? Map.of()
                : rehabilitationRecordsRepository.findByInjuryIds(ids).stream()
                        .collect(Collectors.groupingBy(r -> r.getInjuries().getInjuryId()));
        return injuries.map(i -> new InjuryHistory(i, rehabByInjury.getOrDefault(i.getInjuryId(), List.of())));
    }

    @Override
    public InjuryStatusSummary getStatusSummary() {
        InjuryStatusSummary summary = new InjuryStatusSummary();
        for (Object[] row : injuriesRepository.countGroupByStatus()) {
            summary.add((InjuryStatus) row[0], (Long) row[1]);
        }
        return summary;
    }

    @Override
    public InjuryDetailView getInjuryDetail(Long injuryId) {
        Injuries injury = getInjury(injuryId);
        return new InjuryDetailView(
                new InjuryHistory(injury, rehabilitationRecordsRepository.findByInjuryId(injuryId)),
                claimsRepository.findByInjuryId(injuryId));
    }

    @Override
    @Transactional
    public void changeStatus(Long injuryId, InjuryStatus newStatus) {
        Injuries injury = getInjury(injuryId);
        if (newStatus == null) {
            throw new IllegalArgumentException("변경할 상태를 선택해 주세요.");
        }
        if (injury.getInjuryStatus() == newStatus) {
            throw new IllegalArgumentException("이미 선택한 상태입니다.");
        }
        injury.changeStatus(newStatus);
    }

    @Override
    public RehabilitationRecords getRehabilitation(Long injuryId, Long rehabilitationId) {
        return rehabilitationRecordsRepository
                .findByRehabilitationIdAndInjuries_InjuryId(rehabilitationId, injuryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "재활 기록을 찾을 수 없습니다. id=" + rehabilitationId));
    }

    @Override
    @Transactional
    public void createRehabilitation(Long injuryId, RehabilitationForm form) {
        Injuries injury = getInjury(injuryId);
        RehabilitationRecords record = RehabilitationRecords.forInjury(injury);
        apply(record, injury, form);
        rehabilitationRecordsRepository.save(record);
    }

    @Override
    @Transactional
    public void updateRehabilitation(Long injuryId, Long rehabilitationId, RehabilitationForm form) {
        apply(getRehabilitation(injuryId, rehabilitationId), getInjury(injuryId), form);
    }

    /** 부상일·병원·완료 조건을 검증한 뒤 기록에 반영. 실제 복귀일은 재활 완료일 때만 저장한다. */
    private void apply(RehabilitationRecords record, Injuries injury, RehabilitationForm form) {
        LocalDate injuryDate = injury.getInjuryDate().toLocalDate();
        requireNotBefore("treatmentDate", "치료일", form.getTreatmentDate(), injuryDate);
        requireNotBefore("expectedReturnDate", "복귀 예정일", form.getExpectedReturnDate(), injuryDate);

        boolean completed = form.getRehabilitationStatus() == RehabilitationStatus.COMPLETED;
        if (completed) {
            if (form.getRecoveryProgress() != 100) {
                throw new FieldValidationException("recoveryProgress", "재활 완료는 회복 진행률이 100%여야 합니다.");
            }
            if (form.getActualReturnDate() == null) {
                throw new FieldValidationException("actualReturnDate", "재활 완료는 실제 복귀일을 입력해야 합니다.");
            }
            requireNotBefore("actualReturnDate", "실제 복귀일", form.getActualReturnDate(), injuryDate);
        }
        Hospitals hospital = form.getHospitalId() == null ? null
                : hospitalsRepository.findById(form.getHospitalId())
                        .orElseThrow(() -> new FieldValidationException("hospitalId", "존재하지 않는 병원입니다."));

        record.edit(form.getTreatmentDate(), hospital, form.getTreatmentType().trim(), form.getTreatmentCost(),
                form.getRecoveryProgress(), form.getExpectedReturnDate(),
                completed ? form.getActualReturnDate() : null, form.getRehabilitationStatus(),
                StringUtils.hasText(form.getNotes()) ? form.getNotes().trim() : null);
    }

    private static void requireNotBefore(String field, String label, LocalDate date, LocalDate injuryDate) {
        if (date.isBefore(injuryDate)) {
            throw new FieldValidationException(field, label + "은 부상일(" + injuryDate + ")보다 빠를 수 없습니다.");
        }
    }

    private Injuries getInjury(Long injuryId) {
        return injuriesRepository.findByIdWithAthlete(injuryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "부상 기록을 찾을 수 없습니다. id=" + injuryId));
    }

    @Override
    public List<Hospitals> getHospitals() {
        return hospitalsRepository.findAll(Sort.by("hospitalId"));
    }

    @Override
    public List<Sport> getSports() {
        return sportRepository.findAll(Sort.by("sportId"));
    }
}
