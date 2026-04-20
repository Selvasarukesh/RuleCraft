package com.ruleengine.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EvaluationResponse {
    private boolean matched;
    private String matchedRuleId;
    private String matchedRuleName;
    private Map<String, Object> result;
    private Map<String, Object> inputFacts;
    private long evaluationTimeMs;
    private List<TraceEntry> trace;
    private LocalDateTime evaluatedAt;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TraceEntry {
        private String ruleId;
        private String ruleName;
        private int priority;
        private boolean matched;
        private String reason;
    }
}
