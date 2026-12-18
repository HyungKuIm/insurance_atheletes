package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.AthleteDetailView;
import com.oraclejava.insurance_atheletes.dto.AthleteDetailView.InjuryHistory;
import com.oraclejava.insurance_atheletes.dto.AthleteListRow;
import com.oraclejava.insurance_atheletes.dto.AthleteSearchCondition;
import com.oraclejava.insurance_atheletes.entity.*;
import com.oraclejava.insurance_atheletes.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AthleteServiceImpl implements AthleteService {

    private final AthleteRepository athleteRepository;
    private final SportRepository sportRepository;
    private final PoliciesRepository policiesRepository;
    private final PaymentRepository paymentRepository;
    private final ClaimPaymentRepository claimPaymentRepository;
    private final InjuriesRepository injuriesRepository;
    private final RehabilitationRecordsRepository rehabilitationRecordsRepository;
    private final PredictionRepository predictionRepository;

    @Override
    public Page<AthleteListRow> searchAthletes(AthleteSearchCondition condition) {
        // 정렬은 native query의 order by 로 고정
        PageRequest pageable = PageRequest.of(Math.max(condition.getPage(), 1) - 1, PAGE_SIZE);
        return athleteRepository.searchAthletes(condition.getSportId(), condition.getStatusNameOrNull(),
                condition.getKeywordOrNull(), pageable);
    }

    @Override
    public List<Sport> getSports() {
        return sportRepository.findAll(Sort.by("sportId"));
    }

    @Override
    public AthleteDetailView getAthleteDetail(Long athleteId) {
        Athlete athlete = athleteRepository.findByIdWithDetails(athleteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "선수를 찾을 수 없습니다. id=" + athleteId));

        List<Policies> policies = policiesRepository.findByAthleteIdWithProduct(athleteId);
        Set<Long> activePolicyIds = policies.stream()
                .filter(p -> p.getPolicyStatus() == PolicyStatus.ACTIVE)
                .map(Policies::getPolicyId)
                .collect(Collectors.toSet());

        // 재활 기록을 한 번에 조회해 부상별로 묶는다 (정렬 순서 유지)
        Map<Long, List<RehabilitationRecords>> rehabByInjury = rehabilitationRecordsRepository
                .findByAthleteId(athleteId).stream()
                .collect(Collectors.groupingBy(r -> r.getInjuries().getInjuryId(),
                        LinkedHashMap::new, Collectors.toList()));
        List<InjuryHistory> injuries = injuriesRepository.findByAthleteId(athleteId).stream()
                .map(i -> new InjuryHistory(i, rehabByInjury.getOrDefault(i.getInjuryId(), List.of())))
                .toList();

        // 대표 예측: 유효 계약의 최근 예측 → 없으면 전체 중 최근 예측
        List<Prediction> predictions = predictionRepository.findByAthleteId(athleteId);
        Optional<Prediction> fromActive = predictions.stream()
                .filter(c -> activePolicyIds.contains(c.getPolicies().getPolicyId()))
                .findFirst();
        Prediction current = fromActive.orElse(predictions.isEmpty() ? null : predictions.get(0));

        return AthleteDetailView.builder()
                .athlete(athlete)
                .policyCount(policies.size())
                .activePolicyCount(activePolicyIds.size())
                .totalPaidPremium(paymentRepository.sumPaidPremiumByAthleteId(athleteId))
                .injuryCount(injuries.size())
                .totalClaimPaid(claimPaymentRepository.sumPaidByAthleteId(athleteId))
                .policies(policies)
                .injuries(injuries)
                .predictions(predictions)
                .currentPrediction(current)
                .currentFromActivePolicy(fromActive.isPresent())
                .build();
    }
}
