package com.ruleengine.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import javax.validation.constraints.NotBlank;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RuleGroupRequest {
    @NotBlank(message = "Group name is required")
    private String name;
    private String description;
    private String projectName;
    private Boolean enabled = true;
}
