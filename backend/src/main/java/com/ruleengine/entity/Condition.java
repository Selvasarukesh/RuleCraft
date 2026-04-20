package com.ruleengine.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "conditions")
@Data
@NoArgsConstructor
public class Condition {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private Rule rule;

    @Column(name = "parent_id")
    private UUID parentId;

    @Column(name = "condition_type", nullable = false, length = 10)
    private String conditionType; // LEAF, AND, OR, NOT

    @Column(name = "field_name", length = 100)
    private String fieldName;

    @Column(name = "operator", length = 30)
    private String operator; // EQUALS, NOT_EQUALS, GREATER_THAN, LESS_THAN, CONTAINS, IN, IS_NULL, IS_NOT_NULL

    @Column(name = "field_value", length = 500)
    private String fieldValue;

    @Column(name = "field_type", length = 20)
    private String fieldType = "STRING"; // STRING, NUMBER, BOOLEAN, DATE

    @Column(name = "display_order")
    private Integer displayOrder = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "parent_id")
    @OrderBy("displayOrder ASC")
    private List<Condition> children = new ArrayList<>();
}
