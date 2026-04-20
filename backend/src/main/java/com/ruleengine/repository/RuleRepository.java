package com.ruleengine.repository;

import com.ruleengine.entity.Rule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RuleRepository extends JpaRepository<Rule, UUID> {

    List<Rule> findByGroupIdOrderByPriorityDesc(UUID groupId);

    List<Rule> findByGroupIdAndEnabledTrueOrderByPriorityDesc(UUID groupId);

    @Query("SELECT r FROM Rule r JOIN r.group g WHERE g.name = :groupName AND r.enabled = true ORDER BY r.priority DESC")
    List<Rule> findEnabledRulesByGroupName(@Param("groupName") String groupName);

    @Query("SELECT r FROM Rule r JOIN r.group g WHERE g.name = :groupName AND g.createdBy = :createdBy AND r.enabled = true ORDER BY r.priority DESC")
    List<Rule> findEnabledRulesByGroupNameAndCreatedBy(@Param("groupName") String groupName, @Param("createdBy") String createdBy);

    boolean existsByNameAndGroupId(String name, UUID groupId);

    long countByGroupId(UUID groupId);
}
