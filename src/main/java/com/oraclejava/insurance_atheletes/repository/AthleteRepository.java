package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.dto.AthleteListRow;
import com.oraclejava.insurance_atheletes.entity.Athlete;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AthleteRepository extends JpaRepository<Athlete, Long> {

    /** 회원 ID로 선수 정보 조회 (팀·종목을 함께 fetch join) */
    @Query("""
            select a from Athlete a
              left join fetch a.team
              left join fetch a.sport
             where a.user.userId = :userId
            """)
    Optional<Athlete> findByUserIdWithTeamAndSport(@Param("userId") Long userId);

    /** 선수 ID로 조회 (회원·팀·종목 fetch join) — 선수 상세 화면용 */
    @Query("""
            select a from Athlete a
              join fetch a.user
              left join fetch a.team
              left join fetch a.sport
             where a.athleteId = :athleteId
            """)
    Optional<Athlete> findByIdWithDetails(@Param("athleteId") Long athleteId);

    /**
     * 프로선수 목록 검색 (최신 등록 순). 파라미터가 null이면 해당 조건은 무시.
     * <ul>
     *   <li>보험 가입: policy_status = 'ACTIVE' 인 계약 (선수당 최대 1건, 혹시 여러 건이면 최신 계약)</li>
     *   <li>이탈 위험: 그 유효 계약의 가장 최근 churn_predictions 1건</li>
     * </ul>
     * 선수별 "유효 계약 1건 + 그 계약의 최근 예측 1건" 을 한 번에 구하기 위해 native query 사용.
     */
    @Query(value = """
            select a.athlete_id          as athleteId,
                   u.user_id             as userId,
                   u.name                as athleteName,
                   s.sport_name          as sportName,
                   t.team_name           as teamName,
                   a.athelte_status      as status,
                   p.policy_id           as activePolicyId,
                   cp.risk_level         as riskLevel,
                   cp.churn_probability  as churnProbability
              from athletes a
              join users u on u.user_id = a.user_id
              left join sports s on s.sport_id = a.sport_id
              left join teams t on t.team_id = a.team_id
              left join insurance_policies p
                     on p.policy_id = (select max(p2.policy_id) from insurance_policies p2
                                        where p2.athlete_id = a.athlete_id and p2.policy_status = 'ACTIVE')
              left join churn_predictions cp
                     on cp.prediction_id = (select c.prediction_id from churn_predictions c
                                             where c.policy_id = p.policy_id
                                             order by c.predicted_at desc, c.prediction_id desc
                                             limit 1)
             where (:sportId is null or a.sport_id = :sportId)
               and (:status is null or a.athelte_status = :status)
               and (:keyword is null
                    or u.name like concat('%', :keyword, '%')
                    or t.team_name like concat('%', :keyword, '%'))
             order by a.athlete_id desc
            """,
            countQuery = """
            select count(*)
              from athletes a
              join users u on u.user_id = a.user_id
              left join teams t on t.team_id = a.team_id
             where (:sportId is null or a.sport_id = :sportId)
               and (:status is null or a.athelte_status = :status)
               and (:keyword is null
                    or u.name like concat('%', :keyword, '%')
                    or t.team_name like concat('%', :keyword, '%'))
            """,
            nativeQuery = true)
    Page<AthleteListRow> searchAthletes(@Param("sportId") Long sportId,
                                        @Param("status") String status,
                                        @Param("keyword") String keyword,
                                        Pageable pageable);
}
