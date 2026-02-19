package com.credit.risk.service.strategy;

import com.credit.risk.model.FinancialMetrics;

public interface RiskScoringStrategy {
    int calculateRiskScore(FinancialMetrics metrics);
}
