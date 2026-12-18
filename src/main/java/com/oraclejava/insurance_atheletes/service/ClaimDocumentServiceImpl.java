package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.entity.ClaimDocument;
import com.oraclejava.insurance_atheletes.entity.Claims;
import com.oraclejava.insurance_atheletes.entity.DocumentReviewStatus;
import com.oraclejava.insurance_atheletes.entity.DocumentType;
import com.oraclejava.insurance_atheletes.repository.ClaimDocumentRepository;
import com.oraclejava.insurance_atheletes.repository.ClaimsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@Transactional(readOnly = true)
public class ClaimDocumentServiceImpl implements ClaimDocumentService {

    private final ClaimDocumentRepository documentRepository;
    private final ClaimsRepository claimsRepository;
    /** 저장 루트 (하위에 claim_id 디렉터리) */
    private final Path baseDir;

    public ClaimDocumentServiceImpl(ClaimDocumentRepository documentRepository,
                                    ClaimsRepository claimsRepository,
                                    @Value("${app.upload.claim-documents-dir:uploads/claim-documents}") String baseDir) {
        this.documentRepository = documentRepository;
        this.claimsRepository = claimsRepository;
        this.baseDir = Path.of(baseDir).toAbsolutePath().normalize();
    }

    @Override
    public List<ClaimDocument> getDocuments(Long claimId) {
        return documentRepository.findByClaim_ClaimIdOrderBySubmittedAtDescDocumentIdDesc(claimId);
    }

    @Override
    @Transactional
    public ClaimDocument upload(Long claimId, DocumentType type, MultipartFile file) {
        Claims claim = claimsRepository.findById(claimId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "청구를 찾을 수 없습니다. id=" + claimId));
        if (type == null) {
            throw new IllegalArgumentException("서류 종류를 선택해 주세요.");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("업로드할 파일을 선택해 주세요.");
        }
        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        // 경로 구분자가 섞인 이름은 마지막 부분만 사용 (표시용 이름일 뿐, 저장 경로에는 쓰지 않음)
        originalName = originalName.substring(originalName.lastIndexOf('/') + 1);
        String ext = StringUtils.getFilenameExtension(originalName);
        if (ext == null || !ALLOWED_EXTENSIONS.contains(ext.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("PDF, JPG, PNG 파일만 등록할 수 있습니다.");
        }
        if (originalName.length() > 255) {
            originalName = originalName.substring(originalName.length() - 255);
        }

        // 저장 파일명은 사용자 입력과 무관한 UUID (경로 조작 방지)
        String storedName = UUID.randomUUID() + "." + ext.toLowerCase(Locale.ROOT);
        Path target = resolve(claimId, storedName);
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(target.getParent());
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("파일 저장에 실패했습니다.", e);
        }

        try {
            return documentRepository.save(ClaimDocument.submit(claim, type, originalName, storedName,
                    file.getContentType(), file.getSize()));
        } catch (RuntimeException e) {
            deleteQuietly(target);   // DB 저장 실패 시 고아 파일 정리
            throw e;
        }
    }

    @Override
    @Transactional
    public void review(Long claimId, Long documentId, DocumentReviewStatus status, String note) {
        if (status == null) {
            throw new IllegalArgumentException("확인 결과를 선택해 주세요.");
        }
        String trimmed = StringUtils.hasText(note) ? note.trim() : null;
        if (status == DocumentReviewStatus.REJECTED && trimmed == null) {
            throw new IllegalArgumentException("보완 요청 사유를 입력해 주세요.");
        }
        if (trimmed != null && trimmed.length() > 255) {
            throw new IllegalArgumentException("확인 메모는 255자 이내로 입력해 주세요.");
        }
        getDocument(claimId, documentId).review(status, trimmed);
    }

    @Override
    @Transactional
    public void delete(Long claimId, Long documentId) {
        ClaimDocument document = getDocument(claimId, documentId);
        documentRepository.delete(document);
        documentRepository.flush();
        deleteQuietly(resolve(claimId, document.getStoredName()));
    }

    @Override
    public DocumentFile load(Long claimId, Long documentId) {
        ClaimDocument document = getDocument(claimId, documentId);
        Path path = resolve(claimId, document.getStoredName());
        if (!Files.isReadable(path)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "서류 파일이 없습니다.");
        }
        return new DocumentFile(document, new FileSystemResource(path));
    }

    private ClaimDocument getDocument(Long claimId, Long documentId) {
        return documentRepository.findByDocumentIdAndClaim_ClaimId(documentId, claimId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "서류를 찾을 수 없습니다. id=" + documentId));
    }

    /** baseDir/claimId/storedName — 결과가 baseDir 밖이면 거부 */
    private Path resolve(Long claimId, String storedName) {
        Path path = baseDir.resolve(String.valueOf(claimId)).resolve(storedName).normalize();
        if (!path.startsWith(baseDir)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 파일 경로입니다.");
        }
        return path;
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.warn("서류 파일 삭제 실패: {}", path, e);
        }
    }
}
