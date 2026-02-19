package com.credit.risk.service;

import com.credit.risk.dto.FinancialMetricsRequest;
import com.credit.risk.dto.RiskAssessmentResponse;
import com.credit.risk.exception.UserNotFoundException;
import com.credit.risk.model.FinancialMetrics;
import com.credit.risk.model.RiskAssessment;
import com.credit.risk.model.RiskAssessment.RiskLevel;
import com.credit.risk.model.User;
import com.credit.risk.repository.FinancialMetricsRepository;
import com.credit.risk.repository.RiskAssessmentRepository;
import com.credit.risk.repository.UserRepository;
import com.credit.risk.service.strategy.RiskScoringStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RiskAssessmentService {

    private final UserRepository userRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final FinancialMetricsRepository financialMetricsRepository;
    private final RiskScoringStrategy riskScoringStrategy;

    @Transactional
    public RiskAssessmentResponse assessRisk(FinancialMetricsRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + request.getUserId()));

        // 1. Save Financial Metrics
        FinancialMetrics metrics = FinancialMetrics.builder()
                .user(user)
                .monthlyIncome(request.getMonthlyIncome())
                .totalDebt(request.getTotalDebt())
                .paymentHistoryScore(request.getPaymentHistoryScore())
                .creditScore(request.getCreditScore())
                .build();

        financialMetricsRepository.save(metrics);

        // 2. Calculate Score using Strategy
        int score = riskScoringStrategy.calculateRiskScore(metrics);

        // 3. Determine Risk Level
        RiskLevel level = determineRiskLevel(score);

        // 4. Save Risk Assessment
        RiskAssessment assessment = RiskAssessment.builder()
                .financialMetrics(metrics)
                .riskScore(score)
                .riskLevel(level)
                .build();

        RiskAssessment savedAssessment = riskAssessmentRepository.save(assessment);

        return mapToResponse(savedAssessment);
    }

    @Transactional(readOnly = true)
    public List<RiskAssessmentResponse> getHistory(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with ID: " + userId);
        }
        return riskAssessmentRepository.findAllByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private RiskLevel determineRiskLevel(int score) {
        if (score >= 800)
            return RiskLevel.LOW;
        if (score >= 500)
            return RiskLevel.MEDIUM;
        if (score >= 300)
            return RiskLevel.HIGH;
        return RiskLevel.CRITICAL;
    }

    private RiskAssessmentResponse mapToResponse(RiskAssessment assessment) {
        return RiskAssessmentResponse.builder()
                .assessmentId(assessment.getId())
                .riskScore(assessment.getRiskScore())
                .riskLevel(assessment.getRiskLevel())
                .createdAt(assessment.getCreatedAt())
                .build();
    }
}
