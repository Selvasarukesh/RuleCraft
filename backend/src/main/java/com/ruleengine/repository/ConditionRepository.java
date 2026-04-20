package com.ruleengine.repository;

import com.ruleengine.entity.Condition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ConditionRepository extends JpaRepository<Condition, UUID> {
    List<Condition> findByRuleIdAndParentIdIsNullOrderByDisplayOrderAsc(UUID ruleId);
    void deleteByRuleId(UUID ruleId);
}
