package com.credit.risk.service;

import com.credit.risk.dto.FinancialMetricsRequest;
import com.credit.risk.dto.RiskAssessmentResponse;
import com.credit.risk.model.FinancialMetrics;
import com.credit.risk.model.RiskAssessment;
import com.credit.risk.model.User;
import com.credit.risk.repository.FinancialMetricsRepository;
import com.credit.risk.repository.RiskAssessmentRepository;
import com.credit.risk.repository.UserRepository;
import com.credit.risk.service.strategy.RiskScoringStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RiskAssessmentServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RiskAssessmentRepository riskAssessmentRepository;
    @Mock
    private FinancialMetricsRepository financialMetricsRepository;
    @Mock
    private RiskScoringStrategy riskScoringStrategy;

    @InjectMocks
    private RiskAssessmentService riskAssessmentService;

    private User testUser;
    private FinancialMetricsRequest request;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).fullName("John Doe").build();
        request = FinancialMetricsRequest.builder()
                .userId(1L)
                .monthlyIncome(new BigDecimal("5000"))
                .totalDebt(new BigDecimal("1000"))
                .paymentHistoryScore(90)
                .creditScore(750) // Good
                .build();
    }

    @Test
    void assessRisk_UserExists_CalculatesScoreAndSaves() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(financialMetricsRepository.save(any(FinancialMetrics.class))).thenAnswer(i -> i.getArguments()[0]);
        when(riskScoringStrategy.calculateRiskScore(any(FinancialMetrics.class))).thenReturn(850); // Mock score

        RiskAssessment savedAssessment = RiskAssessment.builder()
                .id(100L)
                .riskScore(850)
                .riskLevel(RiskAssessment.RiskLevel.LOW)
                .createdAt(LocalDateTime.now())
                .build();

        when(riskAssessmentRepository.save(any(RiskAssessment.class))).thenReturn(savedAssessment);

        // When
        RiskAssessmentResponse response = riskAssessmentService.assessRisk(request);

        // Then
        assertNotNull(response);
        assertEquals(850, response.getRiskScore());
        assertEquals(RiskAssessment.RiskLevel.LOW, response.getRiskLevel());

        verify(userRepository).findById(1L);
        verify(financialMetricsRepository).save(any(FinancialMetrics.class));
        verify(riskScoringStrategy).calculateRiskScore(any(FinancialMetrics.class));
        verify(riskAssessmentRepository).save(any(RiskAssessment.class));
    }
}
