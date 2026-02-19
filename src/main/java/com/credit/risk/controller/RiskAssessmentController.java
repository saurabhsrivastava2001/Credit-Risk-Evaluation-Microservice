package com.credit.risk.controller;

import com.credit.risk.dto.FinancialMetricsRequest;
import com.credit.risk.dto.RiskAssessmentResponse;
import com.credit.risk.service.RiskAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risk-assessments")
@RequiredArgsConstructor
@Tag(name = "Risk Assessment API", description = "Endpoints for credit risk evaluation and history")
public class RiskAssessmentController {

    private final RiskAssessmentService riskAssessmentService;

    @Operation(summary = "Evaluate Credit Risk", description = "Calculates a risk score based on financial metrics using a weighted scorecard.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Risk assessment created successfully", content = @Content(schema = @Schema(implementation = RiskAssessmentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/assess")
    public ResponseEntity<RiskAssessmentResponse> assessRisk(@Valid @RequestBody FinancialMetricsRequest request) {
        RiskAssessmentResponse response = riskAssessmentService.assessRisk(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Get Assessment History", description = "Retrieves the history of risk assessments for a specific user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "History retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<RiskAssessmentResponse>> getHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(riskAssessmentService.getHistory(userId));
    }
}
