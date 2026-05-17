package com.statmind.repository;

import java.util.List;

import com.statmind.model.AnalysisHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AnalysisHistoryRepository extends MongoRepository<AnalysisHistory, String> {

    List<AnalysisHistory> findAllByOrderByCreatedAtDesc();
}
