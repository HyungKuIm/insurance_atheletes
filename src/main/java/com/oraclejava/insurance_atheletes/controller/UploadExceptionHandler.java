package com.oraclejava.insurance_atheletes.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * 업로드 용량 초과(spring.servlet.multipart.max-file-size)는 컨트롤러에 도달하기 전에 발생하므로
 * 여기서 받아 업로드하던 화면으로 되돌리고 오류 메시지를 보여준다.
 * 예: POST /admin/claims/{id}/documents → GET /admin/claims/{id}
 * (flash 메시지는 redirect 뷰가 저장한다)
 */
@ControllerAdvice
public class UploadExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUploadSize(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String target = path.endsWith("/documents") ? path.substring(0, path.length() - "/documents".length()) : "/admin";
        // 목록 검색 조건 등 쿼리스트링은 그대로 유지 (이미 인코딩된 원본)
        if (request.getQueryString() != null) {
            target += "?" + request.getQueryString();
        }

        RequestContextUtils.getOutputFlashMap(request)
                .put("errorMessage", "서류 등록 실패: 파일은 10MB 이하만 등록할 수 있습니다.");
        return "redirect:" + target;
    }
}
