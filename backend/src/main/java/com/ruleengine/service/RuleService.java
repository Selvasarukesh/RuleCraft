package com.ruleengine.service;

import com.ruleengine.dto.ConditionRequest;
import com.ruleengine.dto.ConditionResponse;
import com.ruleengine.dto.RuleRequest;
import com.ruleengine.dto.RuleResponse;
import com.ruleengine.entity.AuditLog;
import com.ruleengine.entity.Condition;
import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleGroup;
import com.ruleengine.exception.ResourceNotFoundException;
import com.ruleengine.repository.AuditLogRepository;
import com.ruleengine.repository.ConditionRepository;
import com.ruleengine.repository.RuleGroupRepository;
import com.ruleengine.repository.RuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RuleService {

    private final RuleRepository ruleRepository;
    private final RuleGroupRepository groupRepository;
    private final ConditionRepository conditionRepository;
    private final AuditLogRepository auditLogRepository;

    public List<RuleResponse> findByGroupId(UUID groupId) {
        RuleGroup group = groupRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        if (!group.getCreatedBy().equals(currentUser())) {
            throw new ResourceNotFoundException("Group not found or access denied");
        }
        return ruleRepository.findByGroupIdOrderByPriorityDesc(groupId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public RuleResponse findById(UUID id) {
        return toResponse(getRule(id));
    }

    @Transactional
    public RuleResponse create(UUID groupId, RuleRequest request) {
        RuleGroup group = groupRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + groupId));
        if (!group.getCreatedBy().equals(currentUser())) {
            throw new ResourceNotFoundException("Group not found or access denied");
        }

        Rule rule = new Rule();
        rule.setGroup(group);
        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setPriority(request.getPriority() != null ? request.getPriority() : 0);
        rule.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        rule.setFireMode(request.getFireMode() != null ? request.getFireMode() : "FIRST_MATCH");
        rule.setOutputTemplate(request.getOutputTemplate());
        rule.setCreatedBy(currentUser());

        Rule saved = ruleRepository.save(rule);

        if (request.getConditions() != null) {
            List<Condition> conditions = buildConditions(request.getConditions(), saved, null);
            conditionRepository.saveAll(conditions);
            saved.getConditions().addAll(conditions);
        }

        audit("RULE", saved.getId(), "CREATED", null, Map.of("name", saved.getName(), "groupId", groupId));
        return toResponse(saved);
    }

    @Transactional
    public RuleResponse update(UUID id, RuleRequest request) {
        Rule rule = getRule(id);
        Map<String, Object> oldVal = Map.of("name", rule.getName(), "priority", rule.getPriority());

        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        if (request.getPriority() != null) rule.setPriority(request.getPriority());
        if (request.getEnabled() != null)  rule.setEnabled(request.getEnabled());
        if (request.getFireMode() != null) rule.setFireMode(request.getFireMode());
        rule.setOutputTemplate(request.getOutputTemplate());

        // Rebuild conditions without replacing the managed collection reference
        rule.getConditions().clear();

        if (request.getConditions() != null) {
            List<Condition> conditions = buildConditions(request.getConditions(), rule, null);
            conditionRepository.saveAll(conditions);
            rule.getConditions().addAll(conditions);
        }

        Rule saved = ruleRepository.save(rule);
        audit("RULE", id, "UPDATED", oldVal, Map.of("name", saved.getName()));
        return toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Rule rule = getRule(id);
        audit("RULE", id, "DELETED", Map.of("name", rule.getName()), null);
        ruleRepository.delete(rule);
    }

    @Transactional
    public RuleResponse toggle(UUID id) {
        Rule rule = getRule(id);
        rule.setEnabled(!rule.getEnabled());
        Rule saved = ruleRepository.save(rule);
        audit("RULE", id, "TOGGLED", null, Map.of("enabled", saved.getEnabled()));
        return toResponse(saved);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private List<Condition> buildConditions(List<ConditionRequest> requests, Rule rule, UUID parentId) {
        List<Condition> result = new ArrayList<>();
        if (requests == null) return result;

        for (int i = 0; i < requests.size(); i++) {
            ConditionRequest req = requests.get(i);
            Condition c = new Condition();
            c.setRule(rule);
            c.setParentId(parentId);
            c.setConditionType(req.getConditionType());
            c.setFieldName(req.getFieldName());
            c.setOperator(req.getOperator());
            c.setFieldValue(req.getFieldValue());
            c.setFieldType(req.getFieldType() != null ? req.getFieldType() : "STRING");
            c.setDisplayOrder(i);
            result.add(c);

            if (req.getChildren() != null && !req.getChildren().isEmpty()) {
                Condition saved = conditionRepository.save(c);
                result.addAll(buildConditions(req.getChildren(), rule, saved.getId()));
                result.remove(c);
                result.add(saved);
            }
        }
        return result;
    }

    private Rule getRule(UUID id) {
        Rule rule = ruleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Rule not found: " + id));
        if (!rule.getGroup().getCreatedBy().equals(currentUser())) {
            throw new ResourceNotFoundException("Rule not found or access denied");
        }
        return rule;
    }

    private RuleResponse toResponse(Rule r) {
        List<Condition> roots = r.getConditions().stream()
            .filter(c -> c.getParentId() == null)
            .collect(Collectors.toList());

        return RuleResponse.builder()
            .id(r.getId())
            .groupId(r.getGroup().getId())
            .groupName(r.getGroup().getName())
            .name(r.getName())
            .description(r.getDescription())
            .priority(r.getPriority())
            .enabled(r.getEnabled())
            .fireMode(r.getFireMode())
            .outputTemplate(r.getOutputTemplate())
            .conditions(roots.stream().map(this::toConditionResponse).collect(Collectors.toList()))
            .createdBy(r.getCreatedBy())
            .createdAt(r.getCreatedAt())
            .updatedAt(r.getUpdatedAt())
            .build();
    }

    private ConditionResponse toConditionResponse(Condition c) {
        return ConditionResponse.builder()
            .id(c.getId())
            .conditionType(c.getConditionType())
            .parentId(c.getParentId())
            .fieldName(c.getFieldName())
            .operator(c.getOperator())
            .fieldValue(c.getFieldValue())
            .fieldType(c.getFieldType())
            .displayOrder(c.getDisplayOrder())
            .children(c.getChildren() != null
                ? c.getChildren().stream().map(this::toConditionResponse).collect(Collectors.toList())
                : Collections.emptyList())
            .build();
    }

    private void audit(String entityType, UUID entityId, String action,
                       Map<String, Object> oldVal, Map<String, Object> newVal) {
        AuditLog log = new AuditLog();
        log.setEntityType(entityType); log.setEntityId(entityId);
        log.setAction(action); log.setChangedBy(currentUser());
        log.setOldValue(oldVal); log.setNewValue(newVal);
        auditLogRepository.save(log);
    }

    private String currentUser() {
        try { return SecurityContextHolder.getContext().getAuthentication().getName(); }
        catch (Exception e) { return "system"; }
    }
}
