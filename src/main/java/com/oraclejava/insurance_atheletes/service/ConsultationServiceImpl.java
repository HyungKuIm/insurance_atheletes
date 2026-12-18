package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.ConsultationCreateForm;
import com.oraclejava.insurance_atheletes.dto.ConsultationDetailView;
import com.oraclejava.insurance_atheletes.dto.ConsultationSearchCondition;
import com.oraclejava.insurance_atheletes.dto.ConsultationStatusSummary;
import com.oraclejava.insurance_atheletes.dto.ConsultationUpdateForm;
import com.oraclejava.insurance_atheletes.entity.*;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.repository.AthleteRepository;
import com.oraclejava.insurance_atheletes.repository.ConsultationRepository;
import com.oraclejava.insurance_atheletes.repository.PoliciesRepository;
import com.oraclejava.insurance_atheletes.repository.PredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final PredictionRepository predictionRepository;
    private final AthleteRepository athleteRepository;
    private final PoliciesRepository policiesRepository;

    @Override
    public Page<Consultation> searchConsultations(ConsultationSearchCondition condition) {
        // 정렬은 쿼리의 order by 로 고정
        PageRequest pageable = PageRequest.of(Math.max(condition.getPage(), 1) - 1, PAGE_SIZE);
        return consultationRepository.search(condition.getType(), condition.getStatus(),
                condition.getKeywordOrNull(), pageable);
    }

    @Override
    public ConsultationStatusSummary getStatusSummary() {
        ConsultationStatusSummary summary = new ConsultationStatusSummary();
        for (Object[] row : consultationRepository.countGroupByStatus()) {
            summary.add((ConsultationStatus) row[0], (Long) row[1]);
        }
        return summary;
    }

    @Override
    public ConsultationDetailView getConsultationDetail(Long consultationId) {
        Consultation consultation = consultationRepository.findByIdWithDetails(consultationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "상담을 찾을 수 없습니다. id=" + consultationId));

        List<Consultation> history = consultationRepository.findByAthleteId(consultation.getAthlete().getAthleteId());

        Prediction prediction = consultation.getPolicies() == null ? null
                : predictionRepository.findFirstByPolicies_PolicyIdOrderByPredictedAtDescPredictionIdDesc(
                        consultation.getPolicies().getPolicyId()).orElse(null);

        return new ConsultationDetailView(consultation, history, prediction);
    }

    @Override
    @Transactional
    public ConsultationStatus changeStatus(Long consultationId, ConsultationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("변경할 상태를 선택해 주세요.");
        }
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "상담을 찾을 수 없습니다. id=" + consultationId));

        ConsultationStatus before = consultation.getConsultationStatus();
        if (before == status) {
            throw new IllegalArgumentException("이미 '" + status.getLabel() + "' 상태입니다.");
        }
        consultation.changeStatus(status);
        return before;
    }

    @Override
    public Optional<Athlete> findCustomer(Long athleteId) {
        return athleteId == null ? Optional.empty() : athleteRepository.findByIdWithDetails(athleteId);
    }

    @Override
    public List<Policies> getCustomerPolicies(Long athleteId) {
        return policiesRepository.findByAthleteIdWithProduct(athleteId);
    }

    @Override
    @Transactional
    public Long createConsultation(ConsultationCreateForm form) {
        Athlete athlete = athleteRepository.findById(form.getAthleteId())
                .orElseThrow(() -> new FieldValidationException("athleteId", "존재하지 않는 고객입니다."));

        Policies policy = resolvePolicy(athlete, form.getPolicyId());
        Consultation saved = consultationRepository.save(Consultation.create(athlete, policy,
                form.getConsultationDate(), form.getConsultationType(), form.getConsultationStatus(),
                form.getContent().trim(), satisfactionOf(form)));
        return saved.getConsultationId();
    }

    @Override
    public Consultation getConsultation(Long consultationId) {
        return consultationRepository.findByIdWithDetails(consultationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "상담을 찾을 수 없습니다. id=" + consultationId));
    }

    @Override
    @Transactional
    public void updateConsultation(Long consultationId, ConsultationUpdateForm form) {
        Consultation consultation = getConsultation(consultationId);
        Policies policy = resolvePolicy(consultation.getAthlete(), form.getPolicyId());
        consultation.update(policy, form.getConsultationDate(), form.getConsultationType(),
                form.getConsultationStatus(), form.getContent().trim(), satisfactionOf(form));
    }

    /** 계약 ID → 계약. 해당 고객의 계약이 아니면 policyId 필드 오류 (등록·수정 공통) */
    private Policies resolvePolicy(Athlete athlete, Long policyId) {
        if (policyId == null) {
            return null;
        }
        return policiesRepository.findById(policyId)
                .filter(p -> p.getAthlete() != null && athlete.getAthleteId().equals(p.getAthlete().getAthleteId()))
                .orElseThrow(() -> new FieldValidationException("policyId", "해당 고객의 계약이 아닙니다."));
    }

    /** 만족도는 '상담 완료'일 때만 저장 */
    private static Long satisfactionOf(ConsultationUpdateForm form) {
        return form.getConsultationStatus() == ConsultationStatus.COMPLETED ? form.getSatisfactionScore() : null;
    }

    @Override
    @Transactional
    public void deleteConsultation(Long consultationId) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "상담을 찾을 수 없습니다. id=" + consultationId));
        consultationRepository.delete(consultation);
    }
}
