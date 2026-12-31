package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.*;
import com.oraclejava.insurance_atheletes.entity.*;
import com.oraclejava.insurance_atheletes.exception.FieldValidationException;
import com.oraclejava.insurance_atheletes.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PolicyServiceImpl implements PolicyService {

    /** 갱신할 수 있는 상태 */
    private static final Set<PolicyStatus> RENEWABLE = EnumSet.of(PolicyStatus.ACTIVE, PolicyStatus.OVERDUE, PolicyStatus.EXPIRED);
    /** 해지할 수 있는 상태 */
    private static final Set<PolicyStatus> CANCELABLE = EnumSet.of(PolicyStatus.PENDING, PolicyStatus.ACTIVE, PolicyStatus.OVERDUE);

    private final PoliciesRepository policiesRepository;
    private final PredictionRepository predictionRepository;
    private final PaymentRepository paymentRepository;
    private final CoverageItemsRepository coverageItemsRepository;
    private final ClaimsRepository claimsRepository;
    private final ConsultationRepository consultationRepository;
    private final PSHistoriesRepository historiesRepository;
    private final ProductsRepository productsRepository;
    private final AthleteRepository athleteRepository;

    // ===================== 목록 =====================

    @Override
    public Page<PolicyListRow> searchPolicies(PolicySearchCondition condition) {
        LocalDate today = LocalDate.now();
        LocalDate expiringFrom = condition.isExpiring() ? today : null;
        LocalDate expiringTo = condition.isExpiring() ? today.plusDays(EXPIRING_DAYS) : null;

        Sort sort = condition.isExpiring()
                ? Sort.by(Sort.Order.asc("endDate"), Sort.Order.asc("policyId"))
                : Sort.by(Sort.Order.desc("startDate"), Sort.Order.desc("policyId"));
        PageRequest pageable = PageRequest.of(Math.max(condition.getPage(), 1) - 1, PAGE_SIZE, sort);

        Page<Policies> policies = policiesRepository.search(condition.getStatus(), condition.getKeywordOrNull(),
                expiringFrom, expiringTo, pageable);

        // 이번 페이지 계약들의 최근 예측을 한 번에 조회 (정렬상 계약별 첫 번째가 최근)
        Map<Long, Prediction> latest = new HashMap<>();
        List<Long> ids = policies.map(Policies::getPolicyId).getContent();
        if (!ids.isEmpty()) {
            for (Prediction c : predictionRepository.findByPolicyIds(ids)) {
                latest.putIfAbsent(c.getPolicies().getPolicyId(), c);
            }
        }
        return policies.map(p -> new PolicyListRow(p, latest.get(p.getPolicyId()), today));
    }

    @Override
    public PolicyStatusSummary getStatusSummary() {
        PolicyStatusSummary summary = new PolicyStatusSummary();
        for (Object[] row : policiesRepository.countGroupByStatus()) {
            summary.add((PolicyStatus) row[0], (Long) row[1]);
        }
        LocalDate today = LocalDate.now();
        summary.setExpiringSoon(policiesRepository.countExpiring(today, today.plusDays(EXPIRING_DAYS)));
        return summary;
    }

    // ===================== 상세 =====================

    @Override
    public PolicyDetailView getPolicyDetail(Long policyId) {
        Policies policy = getPolicy(policyId);
        Policies next = policiesRepository.findFirstByPolicies_PolicyId(policyId).orElse(null);

        // 납부 현황
        List<Payments> payments = paymentRepository.findByPolicies_PolicyIdOrderByDueDateDescPaymentIdDesc(policyId);
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal unpaidAmount = BigDecimal.ZERO;
        long paid = 0, late = 0, unpaid = 0;
        for (Payments pm : payments) {
            BigDecimal amount = pm.getPaymentAmount() == null ? BigDecimal.ZERO : pm.getPaymentAmount();
            if (pm.getPaidAt() != null) {
                totalPaid = totalPaid.add(amount);
            }
            if (pm.getPaymentStatus() == PaymentStatus.PAID) paid++;
            else if (pm.getPaymentStatus() == PaymentStatus.LATE) late++;
            else if (pm.getPaymentStatus() == PaymentStatus.UNPAID) {
                unpaid++;
                unpaidAmount = unpaidAmount.add(amount);
            }
        }

        // 이탈 예측: 이 계약 → 없으면 이전 계약의 최근 예측을 참고로
        List<Prediction> predictions = predictionRepository.findByPolicies_PolicyIdOrderByPredictedAtDescPredictionIdDesc(policyId);
        Prediction prediction = predictions.isEmpty() ? null : predictions.get(0);
        boolean fromPrevious = false;
        if (prediction == null && policy.getPreviousPolicy() != null) {
            prediction = predictionRepository.findFirstByPolicies_PolicyIdOrderByPredictedAtDescPredictionIdDesc(
                    policy.getPreviousPolicy().getPolicyId()).orElse(null);
            fromPrevious = prediction != null;
        }

        boolean renewable = RENEWABLE.contains(policy.getPolicyStatus()) && next == null;
        String renewBlockedReason = next != null ? "이미 갱신된 계약입니다 (" + next.getPolicyNumber() + ")."
                : !RENEWABLE.contains(policy.getPolicyStatus()) ? "유효·연체·만료 상태의 계약만 갱신할 수 있습니다." : null;

        return PolicyDetailView.builder()
                .policy(policy)
                .nextPolicy(next)
                .coverages(coverageItemsRepository.findByProduct_ProductIdOrderByCoverageId(policy.getProduct().getProductId()))
                .payments(payments)
                .totalPaid(totalPaid)
                .paidCount(paid)
                .lateCount(late)
                .unpaidCount(unpaid)
                .unpaidAmount(unpaidAmount)
                .prediction(prediction)
                .predictionFromPrevious(fromPrevious)
                .predictions(predictions)
                .claimCount(claimsRepository.countByPolicies_PolicyId(policyId))
                .rejectedClaimCount(claimsRepository.countByPolicies_PolicyIdAndClaimStatus(policyId, ClaimStatus.REJECTED))
                .complaintCount(consultationRepository.countByPolicies_PolicyIdAndConsultationType(policyId, ConsultationType.COMPLAINT))
                .histories(historiesRepository.findByPolicies_PolicyIdOrderByChangeAtAscHistoryIdAsc(policyId))
                .renewable(renewable)
                .renewBlockedReason(renewBlockedReason)
                .cancelable(CANCELABLE.contains(policy.getPolicyStatus()))
                .build();
    }

    @Override
    public Policies getPolicy(Long policyId) {
        return policiesRepository.findByIdWithDetails(policyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "계약을 찾을 수 없습니다. id=" + policyId));
    }

    @Override
    public List<Products> getProducts() {
        return productsRepository.findAllWithCompany();
    }

    // ===================== 수정 =====================

    @Override
    @Transactional
    public void updatePolicy(Long policyId, PolicyUpdateForm form) {
        Policies policy = getPolicy(policyId);

        Products product = productsRepository.findById(form.getProductId())
                .orElseThrow(() -> new FieldValidationException("productId", "존재하지 않는 상품입니다."));
        if (!form.getEndDate().isAfter(form.getStartDate())) {
            throw new FieldValidationException("endDate", "만료일은 시작일 이후여야 합니다.");
        }

        PolicyStatus before = policy.getPolicyStatus();
        PolicyStatus after = form.getPolicyStatus();
        boolean statusChange = after != null && after != before;
        if (statusChange) {
            if (!PolicyUpdateForm.EDITABLE_STATUSES.contains(before)) {
                throw new FieldValidationException("policyStatus", "갱신·해지된 계약은 상태를 변경할 수 없습니다.");
            }
            if (!PolicyUpdateForm.EDITABLE_STATUSES.contains(after)) {
                throw new FieldValidationException("policyStatus", "갱신·해지는 계약 상세의 전용 버튼을 이용해 주세요.");
            }
        }

        policy.updateTerms(product, form.getMonthlyPremium(), form.getStartDate(), form.getEndDate());
        if (statusChange) {
            policy.changeStatus(after);
            historiesRepository.save(PSHistories.of(policy, before, after, "관리자 수정"));
        }
    }

    @Override
    @Transactional
    public Long subscribePolicy(Long athleteId, PolicySubscribeRequest request) {

        // 1. 가입 선수 조회
        Athlete athlete = athleteRepository
                .findById(athleteId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "선수 정보를 찾을 수 없습니다."
                        ));

        // 2. 보험 상품 조회
        Products product = productsRepository
                .findById(request.productId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "보험상품을 찾을 수 없습니다."
                        ));

        // 3. 판매 중인 보험상품인지 확인
        if (!product.isActive()) {
            throw  new IllegalArgumentException(
                    "현재 가입할 수 없는 보험상품입니다."
            );
        }

        // 4. 보험 계약기간 검증
        if (request.startDate().isBefore(LocalDate.now())) {
            throw  new IllegalArgumentException(
                    "보험 시작일은 오늘 이후여야 합니다."
            );
        }

        if (!request.endDate().isAfter(request.startDate())) {
            throw  new IllegalArgumentException(
                    "보험 만료일은 시작일 이후여야 합니다."
            );
        }

        // 5. 동일 상품의 계약기간 중복 여부 확인
        if (policiesRepository.existsOverlappingPolicy(
                athleteId,
                request.productId(),
                request.startDate(),
                request.endDate())) {
            throw  new IllegalStateException(
                    "동일한 보험상품에 이미 가입되어 있습니다."
            );
        }

        // 6. 월 보험료 산정
        BigDecimal monthlyPremium = product.getBasePremium();

        // 7. 신규 보험계약 생성 및 저장
        Policies policy = policiesRepository.save(
                Policies.subscribeOf(
                        athlete,
                        nextPolicyNumber(),
                        product,
                        request.startDate(),
                        request.endDate(),
                        monthlyPremium
                )
        );

        // 8. 보험계약 상태 이력 저장
        historiesRepository.save(
                PSHistories.of(
                        policy,
                        null,
                        PolicyStatus.PENDING,
                        "신규 보험 가입"
                )
        );

        // 9. 1회차 보험료 납부정보 생성
        Payments firstPayment = Payments.create(
                policy,
                monthlyPremium,
                LocalDate.now()
        );

        // 납부정보 저장
        paymentRepository.save(firstPayment);

        return policy.getPolicyId();
    }

    // ===================== 갱신 =====================

    @Override
    @Transactional
    public Long renewPolicy(Long policyId, PolicyRenewForm form) {
        Policies previous = getPolicy(policyId);
        if (!RENEWABLE.contains(previous.getPolicyStatus())) {
            throw new IllegalStateException("유효·연체·만료 상태의 계약만 갱신할 수 있습니다.");
        }
        if (policiesRepository.findFirstByPolicies_PolicyId(policyId).isPresent()) {
            throw new IllegalStateException("이미 갱신된 계약입니다.");
        }
        if (previous.getEndDate() != null && !form.getStartDate().isAfter(previous.getEndDate())) {
            throw new IllegalStateException("갱신 계약 시작일은 기존 만료일(" + previous.getEndDate() + ") 이후여야 합니다.");
        }
        if (!form.getEndDate().isAfter(form.getStartDate())) {
            throw new IllegalStateException("갱신 계약 만료일은 시작일 이후여야 합니다.");
        }

        Policies renewed = policiesRepository.save(Policies.renewOf(previous, nextPolicyNumber(), previous.getProduct(),
                form.getStartDate(), form.getEndDate(), form.getMonthlyPremium()));
        historiesRepository.save(PSHistories.of(renewed, null, PolicyStatus.ACTIVE, "신규/갱신"));

        PolicyStatus before = previous.getPolicyStatus();
        previous.changeStatus(PolicyStatus.RENEWED);
        historiesRepository.save(PSHistories.of(previous, before, PolicyStatus.RENEWED,
                "계약 갱신 (→ " + renewed.getPolicyNumber() + ")"));
        return renewed.getPolicyId();
    }

    /** 다음 계약번호 POL-000000 (현재 최대 + 1) */
    private String nextPolicyNumber() {
        String max = policiesRepository.findMaxPolicyNumber();
        long next = 1;
        if (max != null && max.startsWith("POL-")) {
            next = Long.parseLong(max.substring(4)) + 1;
        }
        return String.format("POL-%06d", next);
    }

    // ===================== 해지 =====================

    @Override
    @Transactional
    public void cancelPolicy(Long policyId, PolicyCancelForm form) {
        Policies policy = getPolicy(policyId);
        if (!CANCELABLE.contains(policy.getPolicyStatus())) {
            throw new IllegalStateException("심사 중·유효·연체 상태의 계약만 해지할 수 있습니다.");
        }
        if (policy.getStartDate() != null && form.getCanceledDate().isBefore(policy.getStartDate())) {
            throw new IllegalStateException("해지일은 계약 시작일(" + policy.getStartDate() + ") 이후여야 합니다.");
        }

        PolicyStatus before = policy.getPolicyStatus();
        String reason = form.getCancelReason().trim();
        policy.cancel(form.getCanceledDate(), reason);
        historiesRepository.save(PSHistories.of(policy, before, PolicyStatus.CANCELED, reason));
    }

    @Override
    public PaymentInfoResponse getPaymentInfo(Long policyId, Long athleteId) {
        // 1. 보험 계약정보 조회
        Policies policies = policiesRepository.findById(policyId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "보험 계약정보가 존재하지 않습니다."
                        )
                );

        // 2. 보험계약 소유자 확인
        if (athleteId == null || !Objects.equals(
                policies.getAthlete().getAthleteId(),
                athleteId
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "해당 보험계약의 조회 권한이 없습니다."
            );
        }

        // 3. 1회차 보험료 조회
        Payments payments = paymentRepository
                .findFirstByPolicies_PolicyIdOrderByDueDateAscPaymentIdAsc(
                        policyId
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "보험료 납부정보가 존재하지 않습니다."
                        )
                );

        // 4. 보험상품 정보 조히
        Products products = policies.getProduct();

        // 5. DTO 변환
        return new PaymentInfoResponse(
                policies.getPolicyId(),
                policies.getPolicyNumber(),
                products.getProductName(),
                products.getCompanies().getCompanyName(),
                policies.getAthlete().getUser().getName(),
                policies.getStartDate(),
                policies.getEndDate(),
                policies.getPolicyStatus().name(),

                // 보험료 납부정보
                payments.getPaymentId(),
                1,
                payments.getPaymentAmount(),
                payments.getDueDate(),
                payments.getPaidAt(),

                payments.getPaymentMethod() != null
                        ? payments.getPaymentMethod().name()
                        : null,

                payments.getPaymentStatus().name()
        );
    }
}
