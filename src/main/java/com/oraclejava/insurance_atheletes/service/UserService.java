package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.entity.User;
import org.springframework.data.domain.Page;

public interface UserService {

    int PAGE_SIZE = 10;

    /**
     * 회원 목록 조회 (페이지당 10건, 최신 회원 순)
     *
     * @param page    1부터 시작하는 페이지 번호
     * @param keyword 이름/이메일 검색어 (null 또는 공백이면 전체)
     */
    Page<User> getUserList(int page, String keyword);
}
