package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.ClaimDetailView;
import com.oraclejava.insurance_atheletes.dto.ClaimSearchCondition;
import com.oraclejava.insurance_atheletes.repository.ClaimPaymentRepository;
import com.oraclejava.insurance_atheletes.repository.RehabilitationRecordsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.oraclejava.insurance_atheletes.dto.ClaimStatusSummary;
import com.oraclejava.insurance_atheletes.entity.ClaimStatus;
import com.oraclejava.insurance_atheletes.entity.Claims;
import com.oraclejava.insurance_atheletes.entity.Sport;
import com.oraclejava.insurance_atheletes.repository.ClaimsRepository;
import com.oraclejava.insurance_atheletes.repository.SportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClaimServiceImpl implements ClaimService {

    private final ClaimsRepository claimsRepository;
    private final SportRepository sportRepository;
    private final RehabilitationRecordsRepository rehabilitationRecordsRepository;
    private final ClaimPaymentRepository claimPaymentRepository;
    private final ClaimDocumentService claimDocumentService;

    @Override
    public Page<Claims> searchClaims(ClaimSearchCondition condition) {
        // 정렬은 쿼리의 order by 로 고정
        PageRequest pageable = PageRequest.of(Math.max(condition.getPage(), 1) - 1, PAGE_SIZE);
        return claimsRepository.search(condition.getStatus(), condition.getSportId(),
                condition.getKeywordOrNull(), pageable);
    }

    @Override
    public ClaimStatusSummary getStatusSummary() {
        ClaimStatusSummary summary = new ClaimStatusSummary();
        for (Object[] row : claimsRepository.countGroupByStatus()) {
            summary.add((ClaimStatus) row[0], (Long) row[1]);
        }
        return summary;
    }

    @Override
    public ClaimDetailView getClaimDetail(Long claimId) {
        Claims claim = claimsRepository.findByIdWithDetails(claimId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "청구를 찾을 수 없습니다. id=" + claimId));
        return ClaimDetailView.builder()
                .claim(claim)
                .rehabilitations(rehabilitationRecordsRepository.findByInjuryId(claim.getInjuries().getInjuryId()))
                .payments(claimPaymentRepository.findByClaims_ClaimIdOrderByPaymentDateDescClaimPaymentIdDesc(claimId))
                .documents(claimDocumentService.getDocuments(claimId))
                .build();
    }

    @Override
    public List<Sport> getSports() {
        return sportRepository.findAll(Sort.by("sportId"));
    }
}
