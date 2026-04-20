package com.ruleengine.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// ─── RuleGroup DTOs ───────────────────────────────────────────────────────────

class RuleGroupDTO {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank private String name;
        private String description;
        private String projectName;
        private Boolean enabled = true;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private UUID id;
        private String name;
        private String description;
        private String projectName;
        private Boolean enabled;
        private String createdBy;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private long ruleCount;
        private long activeRuleCount;
    }
}

// ─── Condition DTOs ───────────────────────────────────────────────────────────

class ConditionDTO {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank private String conditionType; // LEAF, AND, OR, NOT
        private UUID parentId;
        private String fieldName;
        private String operator;
        private String fieldValue;
        private String fieldType;
        private Integer displayOrder;
        private List<Request> children;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private UUID id;
        private String conditionType;
        private UUID parentId;
        private String fieldName;
        private String operator;
        private String fieldValue;
        private String fieldType;
        private Integer displayOrder;
        private List<Response> children;
    }
}

// ─── Rule DTOs ────────────────────────────────────────────────────────────────

class RuleDTO {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank private String name;
        private String description;
        private Integer priority;
        private Boolean enabled;
        private String fireMode;
        private Map<String, Object> outputTemplate;
        private List<ConditionDTO.Request> conditions;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private UUID id;
        private UUID groupId;
        private String groupName;
        private String name;
        private String description;
        private Integer priority;
        private Boolean enabled;
        private String fireMode;
        private Map<String, Object> outputTemplate;
        private List<ConditionDTO.Response> conditions;
        private String createdBy;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}

// ─── Evaluation DTOs ──────────────────────────────────────────────────────────

class EvaluationDTO {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank private String groupName;
        @NotNull  private Map<String, Object> facts;
        private boolean dryRun = false;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private boolean matched;
        private String matchedRuleId;
        private String matchedRuleName;
        private Map<String, Object> result;
        private Map<String, Object> inputFacts;
        private long evaluationTimeMs;
        private List<TraceEntry> trace;
        private LocalDateTime evaluatedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TraceEntry {
        private String ruleName;
        private int priority;
        private boolean matched;
        private String reason;
    }
}

// ─── Auth DTOs ────────────────────────────────────────────────────────────────

class AuthDTO {
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank private String username;
        @NotBlank private String password;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LoginResponse {
        private String token;
        private String username;
        private String fullName;
        private String role;
        private long expiresIn;
    }
}

// ─── Dashboard DTO ────────────────────────────────────────────────────────────

class DashboardDTO {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Stats {
        private long totalGroups;
        private long totalRules;
        private long activeRules;
        private long totalEvaluations;
        private long matchedEvaluations;
        private double matchRate;
        private List<RecentActivity> recentActivity;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RecentActivity {
        private String action;
        private String entity;
        private String changedBy;
        private LocalDateTime changedAt;
    }
}

