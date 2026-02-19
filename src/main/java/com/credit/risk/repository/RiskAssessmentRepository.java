package com.credit.risk.repository;

import com.credit.risk.model.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {

    // Optimized Query: Fetch Key Risk Assessment details alongside User and
    // Financial Metrics
    // distinct fetch to avoid N+1 problem
    @Query("SELECT r FROM RiskAssessment r " +
            "JOIN FETCH r.financialMetrics fm " +
            "JOIN FETCH fm.user u " +
            "WHERE u.id = :userId " +
            "ORDER BY r.createdAt DESC")
    List<RiskAssessment> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM RiskAssessment r " +
            "JOIN FETCH r.financialMetrics fm " +
            "JOIN FETCH fm.user u " +
            "WHERE u.id = :userId " +
            "ORDER BY r.createdAt DESC " +
            "LIMIT 1")
    Optional<RiskAssessment> findLatestByUserId(@Param("userId") Long userId);
}
