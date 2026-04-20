package com.ruleengine.service;

import com.ruleengine.dto.EvaluationRequest;
import com.ruleengine.dto.EvaluationResponse;
import com.ruleengine.engine.RuleEngineExecutor;
import com.ruleengine.entity.EvaluationLog;
import com.ruleengine.repository.EvaluationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class EvaluationService {

    private final RuleEngineExecutor executor;
    private final EvaluationLogRepository evalLogRepository;

    public EvaluationResponse evaluate(EvaluationRequest request) {
        // Use groupId for execution (preferred method)
        EvaluationResponse response = executor.execute(
            request.getGroupId(), request.getFacts(), request.isDryRun());

        if (!request.isDryRun()) {
            persistLog(request, response);
        }
        return response;
    }

    public Page<EvaluationLog> getLogs(String groupName, Pageable pageable) {
        String createdBy = currentUser();
        if (groupName != null && !groupName.isBlank()) {
            return evalLogRepository.findByGroupNameAndCreatedByOrderByEvaluatedAtDesc(groupName, createdBy, pageable);
        }
        return evalLogRepository.findByCreatedByOrderByEvaluatedAtDesc(createdBy, pageable);
    }

    public Map<String, Object> getStats() {
        String createdBy = currentUser();
        long total   = evalLogRepository.countTotal(createdBy);
        long matched = evalLogRepository.countMatched(createdBy);
        double rate  = total > 0 ? (double) matched / total * 100 : 0;
        return Map.of("total", total, "matched", matched, "matchRate",
            Math.round(rate * 100.0) / 100.0);
    }

    private void persistLog(EvaluationRequest req, EvaluationResponse resp) {
        try {
            EvaluationLog log = new EvaluationLog();
            log.setGroupName(req.getGroupName());
            log.setCreatedBy(currentUser());
            log.setInputFacts(req.getFacts());
            log.setOutputResult(resp.getResult());
            log.setMatched(resp.isMatched());
            log.setEvaluationTimeMs(resp.getEvaluationTimeMs());
            if (resp.getMatchedRuleId() != null) {
                try { log.setRuleId(java.util.UUID.fromString(resp.getMatchedRuleId())); }
                catch (Exception ignored) {}
            }
            log.setRuleName(resp.getMatchedRuleName());
            evalLogRepository.save(log);
        } catch (Exception e) {
            log.error("Failed to persist evaluation log: {}", e.getMessage());
        }
    }

    private String currentUser() {
        try { return SecurityContextHolder.getContext().getAuthentication().getName(); }
        catch (Exception e) { return "system"; }
    }
}
