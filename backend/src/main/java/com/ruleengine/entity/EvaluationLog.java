package com.ruleengine.entity;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "evaluation_log")
@Data
@NoArgsConstructor
@TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
public class EvaluationLog {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "group_name", length = 100)
    private String groupName;

    @Column(name = "rule_id")
    private UUID ruleId;

    @Column(name = "rule_name", length = 200)
    private String ruleName;

    @Type(type = "jsonb")
    @Column(name = "input_facts", columnDefinition = "jsonb")
    private Map<String, Object> inputFacts;

    @Type(type = "jsonb")
    @Column(name = "output_result", columnDefinition = "jsonb")
    private Map<String, Object> outputResult;

    @Column(nullable = false)
    private Boolean matched = false;

    @Column(name = "evaluation_time_ms")
    private Long evaluationTimeMs;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @CreationTimestamp
    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt;

    @Column(name = "called_by", length = 200)
    private String calledBy;
}
