package com.oraclejava.insurance_atheletes.dto;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.springframework.data.domain.Page;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * 목록 화면 페이징 정보 (1부터 시작, 페이지 번호 10개 단위 블록).
 * 현재 요청의 검색 파라미터를 유지한 채 page만 바꾼 링크를 {@link #url(int)}로 만든다.
 * 템플릿: th:replace="~{fragments/pagination :: pagination(${nav})}"
 */
@Getter
public class PageNav {

    private static final int BLOCK_SIZE = 10;

    private final int currentPage;
    private final int totalPages;
    private final int startPage;
    private final int endPage;
    private final long totalElements;
    private final UriComponentsBuilder base;

    private PageNav(Page<?> page, UriComponentsBuilder base) {
        this.currentPage = page.getNumber() + 1;
        this.totalPages = Math.max(page.getTotalPages(), 1);
        this.startPage = ((currentPage - 1) / BLOCK_SIZE) * BLOCK_SIZE + 1;
        this.endPage = Math.min(startPage + BLOCK_SIZE - 1, totalPages);
        this.totalElements = page.getTotalElements();
        this.base = base;
    }

    public static PageNav of(Page<?> page, HttpServletRequest request) {
        // 경로 + 원본(이미 인코딩된) 쿼리스트링 그대로 사용 → 상대 URL, context path 포함
        UriComponentsBuilder base = UriComponentsBuilder.fromPath(request.getRequestURI())
                .query(request.getQueryString());
        return new PageNav(page, base);
    }

    /** 현재 검색 조건을 유지하고 page만 바꾼 URL */
    public String url(int page) {
        return base.cloneBuilder().replaceQueryParam("page", page).build().toUriString();
    }

    /** 요청한 페이지가 마지막 페이지를 넘었는지 (삭제 후 등) */
    public static boolean isOutOfRange(Page<?> page, int requestedPage) {
        return page.isEmpty() && requestedPage > 1 && page.getTotalPages() > 0;
    }
}
