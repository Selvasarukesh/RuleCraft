package com.ruleengine.dto;

import lombok.*;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RuleRequest {
    @NotBlank(message = "Rule name is required")
    private String name;
    private String description;
    private Integer priority = 0;
    private Boolean enabled = true;
    private String fireMode = "FIRST_MATCH";
    private Map<String, Object> outputTemplate;
    private List<ConditionRequest> conditions;
}
