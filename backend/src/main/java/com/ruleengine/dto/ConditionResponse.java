package com.ruleengine.dto;

import lombok.*;
import java.util.List;
import java.util.UUID;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ConditionResponse {
    private UUID id;
    private String conditionType;
    private UUID parentId;
    private String fieldName;
    private String operator;
    private String fieldValue;
    private String fieldType;
    private Integer displayOrder;
    private List<ConditionResponse> children;
}
