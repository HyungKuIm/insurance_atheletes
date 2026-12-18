package com.oraclejava.insurance_atheletes.repository;

import com.oraclejava.insurance_atheletes.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    /** 선수의 모든 계약에 대한 이탈 예측 (계약 fetch join, 최근 예측부터) */
    @Query("""
            select c from Prediction c
              join fetch c.policies p
             where p.athlete.athleteId = :athleteId
             order by c.predictedAt desc, c.predictionId desc
            """)
    List<Prediction> findByAthleteId(@Param("athleteId") Long athleteId);

    /** 여러 계약의 이탈 예측 (계약별 최근 예측이 먼저 오도록 정렬) — 목록 화면에서 계약별 최근 1건을 고르는 용도 */
    @Query("""
            select c from Prediction c
             where c.policies.policyId in :policyIds
             order by c.predictedAt desc, c.predictionId desc
            """)
    List<Prediction> findByPolicyIds(@Param("policyIds") java.util.Collection<Long> policyIds);

    /** 계약의 이탈 예측 이력 (최근부터) */
    List<Prediction> findByPolicies_PolicyIdOrderByPredictedAtDescPredictionIdDesc(Long policyId);

    /** 계약의 가장 최근 이탈 예측 */
    Optional<Prediction> findFirstByPolicies_PolicyIdOrderByPredictedAtDescPredictionIdDesc(Long policyId);
}
