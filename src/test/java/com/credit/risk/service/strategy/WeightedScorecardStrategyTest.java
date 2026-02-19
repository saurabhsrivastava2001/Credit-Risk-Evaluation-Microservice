package com.credit.risk.service.strategy;

import com.credit.risk.model.FinancialMetrics;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WeightedScorecardStrategyTest {

    private final WeightedScorecardStrategy strategy = new WeightedScorecardStrategy();

    @Test
    void calculateRiskScore_ExcellentProfile_ReturnsHighScore() {
        // Given
        FinancialMetrics metrics = FinancialMetrics.builder()
                .monthlyIncome(new BigDecimal("10000"))
                .totalDebt(new BigDecimal("1000")) // DTI = 0.1 (Excellent -> 1000)
                .paymentHistoryScore(100) // Excellent -> 1000
                .creditScore(820) // Excellent -> 1000
                .build();

        // Expected:
        // Payment (40%): 1000 * 0.4 = 400
        // DTI (30%): 1000 * 0.3 = 300
        // Credit Util (30%): 1000 * 0.3 = 300
        // Total = 1000

        // When
        int score = strategy.calculateRiskScore(metrics);

        // Then
        assertEquals(1000, score);
    }

    @Test
    void calculateRiskScore_PoorProfile_ReturnsLowScore() {
        // Given
        FinancialMetrics metrics = FinancialMetrics.builder()
                .monthlyIncome(new BigDecimal("2000"))
                .totalDebt(new BigDecimal("1500")) // DTI = 0.75 (Poor -> 200)
                .paymentHistoryScore(50) // Poor/avg -> 500
                .creditScore(550) // Poor -> 100
                .build();

        // Expected:
        // Payment (40%): 500 * 0.4 = 200
        // DTI (30%): 200 * 0.3 = 60
        // Credit Util (30%): 100 * 0.3 = 30
        // Total = 290

        // When
        int score = strategy.calculateRiskScore(metrics);

        // Then
        assertEquals(290, score);
    }

    @Test
    void calculateRiskScore_ZeroIncome_HandlesDivisionByZero() {
        // Given
        FinancialMetrics metrics = FinancialMetrics.builder()
                .monthlyIncome(BigDecimal.ZERO)
                .totalDebt(new BigDecimal("1000"))
                .paymentHistoryScore(50)
                .creditScore(600)
                .build();

        // When
        int score = strategy.calculateRiskScore(metrics);

        // Then
        // DTI should default to 0 score logic if income is 0 (or specifically handled)
        // Check implementation: if income is 0, return 0 for DTI score
        // Payment (40%): 500 * 0.4 = 200
        // DTI (30%): 0 * 0.3 = 0
        // Credit Util (30%): 500 * 0.3 = 150
        // Total = 350
        assertEquals(350, score);
    }
}
