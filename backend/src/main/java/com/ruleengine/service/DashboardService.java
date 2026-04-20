package com.ruleengine.service;

import com.ruleengine.dto.DashboardStats;
import com.ruleengine.entity.AuditLog;
import com.ruleengine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final RuleGroupRepository groupRepository;
    private final RuleRepository ruleRepository;
    private final EvaluationLogRepository evalLogRepository;
    private final AuditLogRepository auditLogRepository;

    public DashboardStats getStats() {
        String user = currentUser();
        long totalGroups      = groupRepository.findByCreatedByOrderByCreatedAtDesc(user).size();
        long totalRules       = ruleRepository.findAll().stream()
            .filter(r -> r.getGroup().getCreatedBy().equals(user)).count();
        long activeRules      = ruleRepository.findAll().stream()
            .filter(r -> r.getGroup().getCreatedBy().equals(user) && r.getEnabled()).count();
        long totalEvaluations = evalLogRepository.countTotal(user);
        long matched          = evalLogRepository.countMatched(user);
        double matchRate      = totalEvaluations > 0 ? (double) matched / totalEvaluations * 100 : 0;

        List<AuditLog> recent = auditLogRepository.findTop20ByChangedByOrderByChangedAtDesc(user);
        List<DashboardStats.RecentActivity> activity = recent.stream()
            .map(a -> DashboardStats.RecentActivity.builder()
                .action(a.getAction())
                .entity(a.getEntityType())
                .changedBy(a.getChangedBy())
                .changedAt(a.getChangedAt())
                .build())
            .collect(Collectors.toList());

        return DashboardStats.builder()
            .totalGroups(totalGroups)
            .totalRules(totalRules)
            .activeRules(activeRules)
            .totalEvaluations(totalEvaluations)
            .matchedEvaluations(matched)
            .matchRate(Math.round(matchRate * 100.0) / 100.0)
            .recentActivity(activity)
            .build();
    }

    private String currentUser() {
        try { return SecurityContextHolder.getContext().getAuthentication().getName(); }
        catch (Exception e) { return "system"; }
    }
}
