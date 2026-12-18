package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.entity.ClaimDocument;
import com.oraclejava.insurance_atheletes.entity.DocumentReviewStatus;
import com.oraclejava.insurance_atheletes.entity.DocumentType;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

/** 보험금 청구 제출 서류 (등록·조회·확인·삭제·다운로드) */
public interface ClaimDocumentService {

    /** 업로드 허용 확장자 */
    Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "jpg", "jpeg", "png");

    /** 청구의 제출 서류 목록 (최근 제출부터) */
    List<ClaimDocument> getDocuments(Long claimId);

    /**
     * 서류 등록 (파일 저장 + 확인 대기 상태로 기록). 청구가 없으면 404.
     *
     * @throws IllegalArgumentException 종류 미선택, 빈 파일, 허용되지 않은 확장자
     */
    ClaimDocument upload(Long claimId, DocumentType type, MultipartFile file);

    /**
     * 서류 확인 결과 기록. 서류가 없으면 404.
     *
     * @throws IllegalArgumentException 상태 미선택, 보완 요청인데 사유 없음
     */
    void review(Long claimId, Long documentId, DocumentReviewStatus status, String note);

    /** 서류 삭제 (기록과 파일 모두). 서류가 없으면 404. */
    void delete(Long claimId, Long documentId);

    /** 다운로드용 파일. 서류나 파일이 없으면 404. */
    DocumentFile load(Long claimId, Long documentId);

    record DocumentFile(ClaimDocument document, Resource resource) {
    }
}
