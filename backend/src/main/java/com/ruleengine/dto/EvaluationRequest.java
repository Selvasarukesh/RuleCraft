package com.ruleengine.dto;

import lombok.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EvaluationRequest {
    @NotNull(message = "Group ID is required")
    private UUID groupId;
    
    // For backward compatibility and reference
    private String groupName;
    
    @NotNull(message = "Facts are required")
    private Map<String, Object> facts;
    private boolean dryRun = false;
}
