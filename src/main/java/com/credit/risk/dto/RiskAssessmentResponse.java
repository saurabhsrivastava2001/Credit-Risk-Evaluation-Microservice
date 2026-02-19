package com.credit.risk.dto;

import com.credit.risk.model.RiskAssessment.RiskLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskAssessmentResponse {

    private Long assessmentId;
    private Integer riskScore;
    private RiskLevel riskLevel;
    private LocalDateTime createdAt;
}
