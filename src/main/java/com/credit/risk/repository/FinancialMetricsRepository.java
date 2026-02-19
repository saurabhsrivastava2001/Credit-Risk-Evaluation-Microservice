package com.credit.risk.repository;

import com.credit.risk.model.FinancialMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FinancialMetricsRepository extends JpaRepository<FinancialMetrics, Long> {
}
