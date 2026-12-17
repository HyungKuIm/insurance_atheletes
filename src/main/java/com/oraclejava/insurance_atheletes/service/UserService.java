package com.oraclejava.insurance_atheletes.service;

import com.oraclejava.insurance_atheletes.dto.UserCreateForm;
import com.oraclejava.insurance_atheletes.dto.UserUpdateForm;
import com.oraclejava.insurance_atheletes.entity.Athlete;
import com.oraclejava.insurance_atheletes.entity.Sport;
import com.oraclejava.insurance_atheletes.entity.Team;
import com.oraclejava.insurance_atheletes.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;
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

    /**
     * 회원 정보 수정. 선수로 등록된 회원이면 선수 정보도 함께 수정한다.
     *
     * @throws com.oraclejava.insurance_atheletes.exception.FieldValidationException
     *         이메일 중복, 선수 필수값 누락, 팀-종목 불일치 등
     */
    void updateUser(Long userId, UserUpdateForm form);

    /**
     * 회원 등록 (비밀번호는 BCrypt로 저장). form.athlete가 true면 선수 정보도 함께 등록한다.
     *
     * @return 생성된 회원 ID
     * @throws com.oraclejava.insurance_atheletes.exception.FieldValidationException
     *         이메일 중복, 비밀번호 불일치, 선수 필수값 누락, 팀-종목 불일치 등
     */
    Long createUser(UserCreateForm form);

    /**
     * 삭제를 막는 연관 데이터 설명 목록 (예: "보험 계약 3건"). 비어 있으면 삭제 가능.
     */
    List<String> getDeleteBlockers(Long userId);

    /**
     * 회원 물리 삭제 (선수 정보가 있으면 함께 삭제). 연관 데이터가 있으면 삭제하지 않는다.
     *
     * @throws com.oraclejava.insurance_atheletes.exception.DeleteNotAllowedException 연관 데이터 존재
     */
    void deleteUser(Long userId);

    /** 수정 폼의 종목 선택 목록 */
    List<Sport> getSports();

    /** 수정 폼의 팀 선택 목록 (종목 포함) */
    List<Team> getTeams();
}
