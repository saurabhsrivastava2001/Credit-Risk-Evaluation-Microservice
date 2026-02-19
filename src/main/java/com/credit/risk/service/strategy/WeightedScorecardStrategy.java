package com.credit.risk.service.strategy;

import com.credit.risk.model.FinancialMetrics;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class WeightedScorecardStrategy implements RiskScoringStrategy {

    private static final BigDecimal MAX_SCORE = BigDecimal.valueOf(1000);

    // Weights
    private static final BigDecimal WEIGHT_PAYMENT_HISTORY = BigDecimal.valueOf(0.40); // 40%
    private static final BigDecimal WEIGHT_DTI = BigDecimal.valueOf(0.30); // 30%
    private static final BigDecimal WEIGHT_CREDIT_UTIL = BigDecimal.valueOf(0.30); // 30%

    @Override
    public int calculateRiskScore(FinancialMetrics metrics) {
        BigDecimal paymentHistoryScore = calculatePaymentHistoryScore(metrics.getPaymentHistoryScore());
        BigDecimal dtiScore = calculateDTIScore(metrics.getMonthlyIncome(), metrics.getTotalDebt());
        BigDecimal creditUtilScore = calculateCreditUtilScore(metrics.getTotalDebt(), metrics.getCreditScore());

        BigDecimal totalScore = paymentHistoryScore.multiply(WEIGHT_PAYMENT_HISTORY)
                .add(dtiScore.multiply(WEIGHT_DTI))
                .add(creditUtilScore.multiply(WEIGHT_CREDIT_UTIL));

        return totalScore.intValue();
    }

    private BigDecimal calculatePaymentHistoryScore(Integer paymentHistory) {
        // Normalize 0-100 input to 0-1000 scale
        return BigDecimal.valueOf(paymentHistory).multiply(BigDecimal.TEN);
    }

    private BigDecimal calculateDTIScore(BigDecimal income, BigDecimal debt) {
        if (income.compareTo(BigDecimal.ZERO) == 0)
            return BigDecimal.ZERO;

        BigDecimal dti = debt.divide(income, 2, RoundingMode.HALF_UP);

        // Lower DTI is better.
        // DTI < 0.30 -> Score 1000 (Excellent)
        // DTI 0.30 - 0.50 -> Score 600 (Fair)
        // DTI > 0.50 -> Score 200 (Poor)

        if (dti.compareTo(BigDecimal.valueOf(0.30)) < 0) {
            return BigDecimal.valueOf(1000);
        } else if (dti.compareTo(BigDecimal.valueOf(0.50)) < 0) {
            return BigDecimal.valueOf(600);
        } else {
            return BigDecimal.valueOf(200);
        }
    }

    private BigDecimal calculateCreditUtilScore(BigDecimal totalDebt, Integer creditScore) {
        // Since we don't have explicit Credit Limit, we infer utilization health from
        // the generic Credit Score (FICO)
        // FICO 800+ -> Excellent utilization -> 1000
        // FICO 700-799 -> Good -> 800
        // FICO 600-699 -> Fair -> 500
        // FICO < 600 -> Poor -> 100

        if (creditScore == null)
            return BigDecimal.valueOf(500); // Neutral assumption if missing

        if (creditScore >= 800)
            return BigDecimal.valueOf(1000);
        if (creditScore >= 700)
            return BigDecimal.valueOf(800);
        if (creditScore >= 600)
            return BigDecimal.valueOf(500);
        return BigDecimal.valueOf(100);
    }
}
