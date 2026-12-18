-- 보험금 청구 제출 서류
-- spring.jpa.hibernate.ddl-auto=none 이므로 이 스크립트를 DB에 직접 실행해야 한다.
--   mysql -h localhost -P 3307 -u <user> -p ins_atheletes < src/main/resources/db/claim_documents.sql
--
-- document_type : CLAIM_FORM / DIAGNOSIS / MEDICAL_RECEIPT / MEDICAL_DETAIL / ACCIDENT_REPORT
--                 / ID_COPY / BANK_ACCOUNT / OTHER   (entity.DocumentType)
-- review_status : PENDING(확인 대기) / VERIFIED(확인 완료) / REJECTED(보완 요청)   (entity.DocumentReviewStatus)
-- stored_name   : 서버에 저장된 파일명 (claim_id 디렉터리 아래, UUID 기반) — 원본 파일명은 file_name

CREATE TABLE IF NOT EXISTS `claim_documents` (
  `document_id`   bigint       NOT NULL AUTO_INCREMENT,
  `claim_id`      bigint       NOT NULL,
  `document_type` varchar(50)  NOT NULL,
  `file_name`     varchar(255) NOT NULL,
  `stored_name`   varchar(255) NOT NULL,
  `content_type`  varchar(100) DEFAULT NULL,
  `file_size`     bigint       DEFAULT NULL,
  `submitted_at`  datetime     NOT NULL,
  `review_status` varchar(30)  NOT NULL DEFAULT 'PENDING',
  `review_note`   varchar(255) DEFAULT NULL,
  `reviewed_at`   datetime     DEFAULT NULL,
  PRIMARY KEY (`document_id`),
  KEY `claim_id` (`claim_id`),
  CONSTRAINT `claim_documents_ibfk_1` FOREIGN KEY (`claim_id`) REFERENCES `insurance_claims` (`claim_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
