package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.User;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface UserService {

    int PAGE_SIZE = 10;

    /**
     * 회원 목록 조회 (페이지당 10건, 최신 회원 순)
     *
     * @param page    1부터 시작하는 페이지 번호
     * @param keyword 이름/이메일 검색어 (null 또는 공백이면 전체)
     */
    Page<User> getUserList(int page, String keyword);

    /** 회원 단건 조회. 없으면 404 */
    User getUser(Long userId);

    /** 회원에 연결된 선수 정보(팀·종목 포함). 선수가 아닌 회원(관리자 등)은 empty */
    Optional<Athlete> getAthleteByUserId(Long userId);
}
