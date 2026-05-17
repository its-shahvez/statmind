package com.statmind.service;

import java.time.Instant;
import java.util.List;

import com.statmind.dto.AnalysisRequest;
import com.statmind.dto.AnalysisResponse;
import com.statmind.model.AnalysisHistory;
import com.statmind.repository.AnalysisHistoryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AnalysisService {

    private static final int PREVIEW_LIMIT = 700;

    private final GroqClient groqClient;
    private final AnalysisHistoryRepository repository;
    private final int maxCsvCharacters;

    public AnalysisService(
            GroqClient groqClient,
            AnalysisHistoryRepository repository,
            @Value("${app.analysis.max-csv-characters}") int maxCsvCharacters
    ) {
        this.groqClient = groqClient;
        this.repository = repository;
        this.maxCsvCharacters = maxCsvCharacters;
    }

    public AnalysisResponse analyze(AnalysisRequest request) {
        String csvData = normalize(request.csvData());
        String question = normalize(request.question());

        if (csvData.length() > maxCsvCharacters) {
            throw new IllegalArgumentException(
                    "CSV data is too large. Maximum allowed characters: " + maxCsvCharacters
            );
        }

        String result = groqClient.analyze(csvData, question);
        AnalysisHistory saved = repository.save(
                new AnalysisHistory(question, csvData, result, Instant.now())
        );

        return toResponse(saved);
    }

    public List<AnalysisResponse> history() {
        return repository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AnalysisResponse toResponse(AnalysisHistory history) {
        return new AnalysisResponse(
                history.getId(),
                history.getQuestion(),
                preview(history.getCsvData()),
                history.getResult(),
                history.getCreatedAt()
        );
    }

    private String normalize(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (!StringUtils.hasText(trimmed)) {
            throw new IllegalArgumentException("Input cannot be empty");
        }
        return trimmed;
    }

    private String preview(String csvData) {
        if (csvData == null || csvData.length() <= PREVIEW_LIMIT) {
            return csvData;
        }
        return csvData.substring(0, PREVIEW_LIMIT) + "\n...";
    }
}
