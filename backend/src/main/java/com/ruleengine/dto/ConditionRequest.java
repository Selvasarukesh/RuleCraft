package com.ruleengine.dto;

import lombok.*;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ConditionRequest {
    @NotBlank(message = "Condition type is required")
    private String conditionType;
    private UUID parentId;
    private String fieldName;
    private String operator;
    private String fieldValue;
    private String fieldType;
    private Integer displayOrder;
    private List<ConditionRequest> children;
}
