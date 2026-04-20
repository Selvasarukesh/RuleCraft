package com.ruleengine.repository;

import com.ruleengine.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    Page<AuditLog> findByEntityIdOrderByChangedAtDesc(UUID entityId, Pageable pageable);
    Page<AuditLog> findAllByOrderByChangedAtDesc(Pageable pageable);
    List<AuditLog> findTop20ByOrderByChangedAtDesc();
    List<AuditLog> findTop20ByChangedByOrderByChangedAtDesc(String changedBy);
}
