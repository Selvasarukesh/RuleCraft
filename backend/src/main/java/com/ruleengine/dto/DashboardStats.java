package com.ruleengine.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardStats {
    private long totalGroups;
    private long totalRules;
    private long activeRules;
    private long totalEvaluations;
    private long matchedEvaluations;
    private double matchRate;
    private List<RecentActivity> recentActivity;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RecentActivity {
        private String action;
        private String entity;
        private String changedBy;
        private LocalDateTime changedAt;
    }
}
