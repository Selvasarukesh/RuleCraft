package com.ruleengine.engine;

import com.ruleengine.dto.EvaluationResponse;
import com.ruleengine.entity.Condition;
import com.ruleengine.entity.Rule;
import com.ruleengine.repository.RuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class RuleEngineExecutor {

    private final RuleRepository ruleRepository;
    private final ConditionEvaluator conditionEvaluator;
    private final TemplateProcessor templateProcessor;

    // ── Preferred: Execute by Group ID (UUID) ──────────────────────────────────
    public EvaluationResponse execute(UUID groupId, Map<String, Object> facts, boolean dryRun) {
        String createdBy = currentUser();
        return execute(groupId, facts, dryRun, createdBy);
    }

    public EvaluationResponse execute(UUID groupId, Map<String, Object> facts, boolean dryRun, String createdBy) {
        long startTime = System.currentTimeMillis();

        List<Rule> rules = ruleRepository.findByGroupIdAndEnabledTrueOrderByPriorityDesc(groupId);
        List<EvaluationResponse.TraceEntry> trace = new ArrayList<>();

        Rule matchedRule = null;

        for (Rule rule : rules) {
            boolean matched = evaluateRule(rule, facts);

            trace.add(EvaluationResponse.TraceEntry.builder()
                .ruleId(rule.getId().toString())
                .ruleName(rule.getName())
                .priority(rule.getPriority())
                .matched(matched)
                .reason(matched ? "All conditions satisfied" : "One or more conditions failed")
                .build());

            if (matched) {
                matchedRule = rule;
                if ("FIRST_MATCH".equalsIgnoreCase(rule.getFireMode())) break;
            }
        }

        long elapsed = System.currentTimeMillis() - startTime;
        Map<String, Object> result = new HashMap<>();

        if (matchedRule != null) {
            result = templateProcessor.process(matchedRule.getOutputTemplate(), facts);
        }

        return EvaluationResponse.builder()
            .matched(matchedRule != null)
            .matchedRuleId(matchedRule != null ? matchedRule.getId().toString() : null)
            .matchedRuleName(matchedRule != null ? matchedRule.getName() : null)
            .result(result)
            .inputFacts(facts)
            .evaluationTimeMs(elapsed)
            .trace(trace)
            .evaluatedAt(LocalDateTime.now())
            .build();
    }

    // ── Legacy: Execute by Group Name (kept for backward compatibility) ────────
    @Deprecated(since = "1.1.0", forRemoval = true)
    public EvaluationResponse execute(String groupName, Map<String, Object> facts, boolean dryRun) {
        String createdBy = currentUser();
        return execute(groupName, facts, dryRun, createdBy);
    }

    @Deprecated(since = "1.1.0", forRemoval = true)
    public EvaluationResponse execute(String groupName, Map<String, Object> facts, boolean dryRun, String createdBy) {
        long startTime = System.currentTimeMillis();

        List<Rule> rules = ruleRepository.findEnabledRulesByGroupNameAndCreatedBy(groupName, createdBy);
        List<EvaluationResponse.TraceEntry> trace = new ArrayList<>();

        Rule matchedRule = null;

        for (Rule rule : rules) {
            boolean matched = evaluateRule(rule, facts);

            trace.add(EvaluationResponse.TraceEntry.builder()
                .ruleId(rule.getId().toString())
                .ruleName(rule.getName())
                .priority(rule.getPriority())
                .matched(matched)
                .reason(matched ? "All conditions satisfied" : "One or more conditions failed")
                .build());

            if (matched) {
                matchedRule = rule;
                if ("FIRST_MATCH".equalsIgnoreCase(rule.getFireMode())) break;
            }
        }

        long elapsed = System.currentTimeMillis() - startTime;
        Map<String, Object> result = new HashMap<>();

        if (matchedRule != null) {
            result = templateProcessor.process(matchedRule.getOutputTemplate(), facts);
        }

        return EvaluationResponse.builder()
            .matched(matchedRule != null)
            .matchedRuleId(matchedRule != null ? matchedRule.getId().toString() : null)
            .matchedRuleName(matchedRule != null ? matchedRule.getName() : null)
            .result(result)
            .inputFacts(facts)
            .evaluationTimeMs(elapsed)
            .trace(trace)
            .evaluatedAt(LocalDateTime.now())
            .build();
    }

    private boolean evaluateRule(Rule rule, Map<String, Object> facts) {
        List<Condition> rootConditions = new ArrayList<>();
        for (Condition c : rule.getConditions()) {
            if (c.getParentId() == null) rootConditions.add(c);
        }

        if (rootConditions.isEmpty()) return true;

        // If multiple root conditions, treat as AND
        for (Condition root : rootConditions) {
            if (!conditionEvaluator.evaluate(root, facts)) return false;
        }
        return true;
    }

    private String currentUser() {
        try { return SecurityContextHolder.getContext().getAuthentication().getName(); }
        catch (Exception e) { return "system"; }
    }
}
