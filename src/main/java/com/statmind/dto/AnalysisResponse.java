package com.statmind.dto;

import java.time.Instant;

public record AnalysisResponse(
        String id,
        String question,
        String csvPreview,
        String result,
        Instant createdAt
) {
}
