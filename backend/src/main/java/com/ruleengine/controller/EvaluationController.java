package com.ruleengine.controller;

import com.ruleengine.dto.*;
import com.ruleengine.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/evaluate")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping
    public ResponseEntity<ApiResponse<EvaluationResponse>> evaluate(
            @Valid @RequestBody EvaluationRequest request) {
        request.setDryRun(false);
        return ResponseEntity.ok(ApiResponse.ok(evaluationService.evaluate(request)));
    }

    @PostMapping("/dry-run")
    public ResponseEntity<ApiResponse<EvaluationResponse>> dryRun(
            @Valid @RequestBody EvaluationRequest request) {
        request.setDryRun(true);
        return ResponseEntity.ok(ApiResponse.ok(evaluationService.evaluate(request)));
    }

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<Page<?>>> getLogs(
            @RequestParam(required = false) String groupName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.ok(evaluationService.getLogs(groupName, pageable)));
    }
}
