package com.ruleengine.service;

import com.ruleengine.dto.RuleGroupRequest;
import com.ruleengine.dto.RuleGroupResponse;
import com.ruleengine.entity.AuditLog;
import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleGroup;
import com.ruleengine.exception.ResourceNotFoundException;
import com.ruleengine.exception.DuplicateResourceException;
import com.ruleengine.repository.AuditLogRepository;
import com.ruleengine.repository.RuleGroupRepository;
import com.ruleengine.repository.RuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RuleGroupService {

    private final RuleGroupRepository groupRepository;
    private final RuleRepository ruleRepository;
    private final AuditLogRepository auditLogRepository;

    public List<RuleGroupResponse> findAll() {
        return groupRepository.findByCreatedByOrderByCreatedAtDesc(currentUser()).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    public RuleGroupResponse findById(UUID id) {
        return toResponse(getGroup(id));
    }

    @Transactional
    public RuleGroupResponse create(RuleGroupRequest request) {
        String user = currentUser();
        if (groupRepository.existsByNameAndCreatedBy(request.getName(), user)) {
            throw new DuplicateResourceException("Group with name '" + request.getName() + "' already exists for user " + user);
        }
        RuleGroup group = new RuleGroup();
        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group.setProjectName(request.getProjectName());
        group.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        group.setCreatedBy(user);
        RuleGroup saved = groupRepository.save(group);
        audit("RULE_GROUP", saved.getId(), "CREATED", null, toAuditMap(saved));
        return toResponse(saved);
    }

    @Transactional
    public RuleGroupResponse update(UUID id, RuleGroupRequest request) {
        RuleGroup group = getGroup(id);
        // Ensure user owns the group
        if (!group.getCreatedBy().equals(currentUser())) {
            throw new ResourceNotFoundException("Group not found or access denied");
        }
        Map<String, Object> oldVal = toAuditMap(group);

        String user = currentUser();
        if (!group.getName().equals(request.getName()) && groupRepository.existsByNameAndCreatedBy(request.getName(), user)) {
            throw new DuplicateResourceException("Group with name '" + request.getName() + "' already exists for user " + user);
        }
        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group.setProjectName(request.getProjectName());
        if (request.getEnabled() != null) group.setEnabled(request.getEnabled());

        RuleGroup saved = groupRepository.save(group);
        audit("RULE_GROUP", saved.getId(), "UPDATED", oldVal, toAuditMap(saved));
        return toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        RuleGroup group = getGroup(id);
        if (!group.getCreatedBy().equals(currentUser())) {
            throw new ResourceNotFoundException("Group not found or access denied");
        }
        audit("RULE_GROUP", id, "DELETED", toAuditMap(group), null);
        groupRepository.delete(group);
    }

    @Transactional
    public RuleGroupResponse toggle(UUID id) {
        RuleGroup group = getGroup(id);
        if (!group.getCreatedBy().equals(currentUser())) {
            throw new ResourceNotFoundException("Group not found or access denied");
        }
        group.setEnabled(!group.getEnabled());
        RuleGroup saved = groupRepository.save(group);
        audit("RULE_GROUP", id, "TOGGLED", null, Map.of("enabled", saved.getEnabled()));
        return toResponse(saved);
    }

    private RuleGroup getGroup(UUID id) {
        return groupRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Rule group not found: " + id));
    }

    private RuleGroupResponse toResponse(RuleGroup g) {
        long total  = ruleRepository.countByGroupId(g.getId());
        long active = ruleRepository.findByGroupIdAndEnabledTrueOrderByPriorityDesc(g.getId()).size();
        return RuleGroupResponse.builder()
            .id(g.getId()).name(g.getName()).description(g.getDescription())
            .projectName(g.getProjectName()).enabled(g.getEnabled())
            .createdBy(g.getCreatedBy()).createdAt(g.getCreatedAt()).updatedAt(g.getUpdatedAt())
            .ruleCount(total).activeRuleCount(active)
            .build();
    }

    private void audit(String entityType, UUID entityId, String action,
                       Map<String, Object> oldVal, Map<String, Object> newVal) {
        AuditLog log = new AuditLog();
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setChangedBy(currentUser());
        log.setOldValue(oldVal);
        log.setNewValue(newVal);
        auditLogRepository.save(log);
    }

    private Map<String, Object> toAuditMap(RuleGroup g) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", g.getId()); m.put("name", g.getName());
        m.put("enabled", g.getEnabled()); m.put("projectName", g.getProjectName());
        return m;
    }

    private String currentUser() {
        try { return SecurityContextHolder.getContext().getAuthentication().getName(); }
        catch (Exception e) { return "system"; }
    }
}
