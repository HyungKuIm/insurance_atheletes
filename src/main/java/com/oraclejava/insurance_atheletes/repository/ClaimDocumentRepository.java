package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.ClaimDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, Long> {

    /** 청구의 제출 서류 (최근 제출부터) */
    List<ClaimDocument> findByClaim_ClaimIdOrderBySubmittedAtDescDocumentIdDesc(Long claimId);

    /** 청구에 속한 서류 1건 (다른 청구의 서류 ID로 접근하는 것을 막기 위해 claimId 함께 확인) */
    Optional<ClaimDocument> findByDocumentIdAndClaim_ClaimId(Long documentId, Long claimId);
}
