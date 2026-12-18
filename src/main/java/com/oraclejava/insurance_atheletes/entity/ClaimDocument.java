package com.oraclejava.insurance_atheletes.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 보험금 청구 제출 서류 (DDL: src/main/resources/db/claim_documents.sql) */
@Entity
@Table(name = "claim_documents")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClaimDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long documentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id")
    private Claims claim;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    /** 원본 파일명 (화면 표시·다운로드용) */
    private String fileName;

    /** 서버에 저장된 파일명 (claim_id 디렉터리 아래) */
    private String storedName;

    private String contentType;

    private Long fileSize;

    private LocalDateTime submittedAt;

    @Enumerated(EnumType.STRING)
    private DocumentReviewStatus reviewStatus;

    private String reviewNote;

    private LocalDateTime reviewedAt;

    /** 서류 등록 (확인 대기 상태로 시작) */
    public static ClaimDocument submit(Claims claim, DocumentType type, String fileName, String storedName,
                                       String contentType, Long fileSize) {
        ClaimDocument d = new ClaimDocument();
        d.claim = claim;
        d.documentType = type;
        d.fileName = fileName;
        d.storedName = storedName;
        d.contentType = contentType;
        d.fileSize = fileSize;
        d.submittedAt = LocalDateTime.now();
        d.reviewStatus = DocumentReviewStatus.PENDING;
        return d;
    }

    /** 서류 확인 결과 기록 */
    public void review(DocumentReviewStatus status, String note) {
        this.reviewStatus = status;
        this.reviewNote = note;
        this.reviewedAt = status == DocumentReviewStatus.PENDING ? null : LocalDateTime.now();
    }

    /** 사람이 읽기 쉬운 파일 크기 (예: 1.2 MB) */
    public String getFileSizeText() {
        if (fileSize == null) return "-";
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        return String.format("%.1f MB", fileSize / (1024.0 * 1024));
    }
}
