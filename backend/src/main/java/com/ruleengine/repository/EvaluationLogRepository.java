package com.ruleengine.repository;

import com.ruleengine.entity.EvaluationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EvaluationLogRepository extends JpaRepository<EvaluationLog, UUID> {
    Page<EvaluationLog> findByGroupNameAndCreatedByOrderByEvaluatedAtDesc(String groupName, String createdBy, Pageable pageable);
    Page<EvaluationLog> findByCreatedByOrderByEvaluatedAtDesc(String createdBy, Pageable pageable);

    @Query("SELECT COUNT(e) FROM EvaluationLog e WHERE e.matched = true AND e.createdBy = :createdBy")
    long countMatched(String createdBy);

    @Query("SELECT COUNT(e) FROM EvaluationLog e WHERE e.createdBy = :createdBy")
    long countTotal(String createdBy);
}
