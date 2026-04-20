package com.ruleengine.engine;

import com.ruleengine.entity.Condition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ConditionEvaluator {

    public boolean evaluate(Condition condition, Map<String, Object> facts) {
        if (condition == null) return true;

        switch (condition.getConditionType().toUpperCase()) {
            case "AND": return evaluateAnd(condition, facts);
            case "OR":  return evaluateOr(condition, facts);
            case "NOT": return evaluateNot(condition, facts);
            case "LEAF": return evaluateLeaf(condition, facts);
            default:
                log.warn("Unknown condition type: {}", condition.getConditionType());
                return false;
        }
    }

    private boolean evaluateAnd(Condition condition, Map<String, Object> facts) {
        if (condition.getChildren() == null || condition.getChildren().isEmpty()) return true;
        return condition.getChildren().stream().allMatch(c -> evaluate(c, facts));
    }

    private boolean evaluateOr(Condition condition, Map<String, Object> facts) {
        if (condition.getChildren() == null || condition.getChildren().isEmpty()) return false;
        return condition.getChildren().stream().anyMatch(c -> evaluate(c, facts));
    }

    private boolean evaluateNot(Condition condition, Map<String, Object> facts) {
        if (condition.getChildren() == null || condition.getChildren().isEmpty()) return true;
        return !evaluate(condition.getChildren().get(0), facts);
    }

    private boolean evaluateLeaf(Condition condition, Map<String, Object> facts) {
        String fieldName = condition.getFieldName();
        String operator  = condition.getOperator();
        String expected  = condition.getFieldValue();
        String fieldType = condition.getFieldType() != null ? condition.getFieldType() : "STRING";

        if (fieldName == null || operator == null) return false;

        Object actualObj = facts.get(fieldName);

        // Handle null-checks first
        if ("IS_NULL".equalsIgnoreCase(operator))     return actualObj == null;
        if ("IS_NOT_NULL".equalsIgnoreCase(operator)) return actualObj != null;
        if (actualObj == null) return false;

        String actual = actualObj.toString().trim();

        try {
            switch (operator.toUpperCase()) {
                case "EQUALS":
                case "EQ":           return compareValues(actual, expected, fieldType) == 0;
                case "NOT_EQUALS":
                case "NEQ":          return compareValues(actual, expected, fieldType) != 0;
                case "GREATER_THAN":
                case "GT":           return compareValues(actual, expected, fieldType) > 0;
                case "GREATER_THAN_OR_EQUAL":
                case "GTE":          return compareValues(actual, expected, fieldType) >= 0;
                case "LESS_THAN":
                case "LT":           return compareValues(actual, expected, fieldType) < 0;
                case "LESS_THAN_OR_EQUAL":
                case "LTE":          return compareValues(actual, expected, fieldType) <= 0;
                case "CONTAINS":     return actual.toLowerCase().contains(expected.toLowerCase());
                case "NOT_CONTAINS":  return !actual.toLowerCase().contains(expected.toLowerCase());
                case "STARTS_WITH":  return actual.toLowerCase().startsWith(expected.toLowerCase());
                case "ENDS_WITH":    return actual.toLowerCase().endsWith(expected.toLowerCase());
                case "IN":           return isInList(actual, expected);
                case "NOT_IN":       return !isInList(actual, expected);
                case "REGEX":        return actual.matches(expected);
                default:
                    log.warn("Unknown operator: {}", operator);
                    return false;
            }
        } catch (Exception e) {
            log.error("Error evaluating condition field={} op={} expected={} actual={}: {}",
                fieldName, operator, expected, actual, e.getMessage());
            return false;
        }
    }

    private int compareValues(String actual, String expected, String fieldType) {
        switch (fieldType.toUpperCase()) {
            case "NUMBER": {
                double a = Double.parseDouble(actual);
                double b = Double.parseDouble(expected);
                return Double.compare(a, b);
            }
            case "BOOLEAN": {
                boolean a = Boolean.parseBoolean(actual);
                boolean b = Boolean.parseBoolean(expected);
                return Boolean.compare(a, b);
            }
            case "DATE": {
                LocalDate a = LocalDate.parse(actual);
                LocalDate b = LocalDate.parse(expected);
                return a.compareTo(b);
            }
            default:
                return actual.compareToIgnoreCase(expected);
        }
    }

    private boolean isInList(String actual, String listStr) {
        if (listStr == null) return false;
        List<String> values = Arrays.asList(listStr.split(","));
        return values.stream().map(String::trim).anyMatch(v -> v.equalsIgnoreCase(actual));
    }
}
