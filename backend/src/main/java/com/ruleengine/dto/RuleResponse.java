package com.ruleengine.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RuleResponse {
    private UUID id;
    private UUID groupId;
    private String groupName;
    private String name;
    private String description;
    private Integer priority;
    private Boolean enabled;
    private String fireMode;
    private Map<String, Object> outputTemplate;
    private List<ConditionResponse> conditions;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
