package com.statmind.dto;

import jakarta.validation.constraints.NotBlank;

public record AnalysisRequest(
        @NotBlank(message = "CSV data is required") String csvData,
        @NotBlank(message = "Question is required") String question
) {
}
