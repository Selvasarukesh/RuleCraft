package com.ruleengine.repository;

import com.ruleengine.entity.RuleGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RuleGroupRepository extends JpaRepository<RuleGroup, UUID> {
    Optional<RuleGroup> findByName(String name);
    Optional<RuleGroup> findByNameAndCreatedBy(String name, String createdBy);
    List<RuleGroup> findByEnabledTrueOrderByCreatedAtDesc();
    List<RuleGroup> findByCreatedByOrderByCreatedAtDesc(String createdBy);
    List<RuleGroup> findByCreatedByAndEnabledTrueOrderByCreatedAtDesc(String createdBy);
    boolean existsByName(String name);
    boolean existsByNameAndCreatedBy(String name, String createdBy);

    @Query("SELECT rg FROM RuleGroup rg LEFT JOIN FETCH rg.rules WHERE rg.id = :id")
    Optional<RuleGroup> findByIdWithRules(UUID id);
}
