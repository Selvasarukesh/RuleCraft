package com.ruleengine.controller;

import com.ruleengine.dto.*;
import com.ruleengine.service.RuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/groups/{groupId}/rules")
@RequiredArgsConstructor
public class RuleController {

    private final RuleService ruleService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RuleResponse>>> getAll(@PathVariable UUID groupId) {
        return ResponseEntity.ok(ApiResponse.ok(ruleService.findByGroupId(groupId)));
    }

    @GetMapping("/{ruleId}")
    public ResponseEntity<ApiResponse<RuleResponse>> getById(
            @PathVariable UUID groupId, @PathVariable UUID ruleId) {
        return ResponseEntity.ok(ApiResponse.ok(ruleService.findById(ruleId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RuleResponse>> create(
            @PathVariable UUID groupId, @Valid @RequestBody RuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.ok("Rule created", ruleService.create(groupId, request)));
    }

    @PutMapping("/{ruleId}")
    public ResponseEntity<ApiResponse<RuleResponse>> update(
            @PathVariable UUID groupId, @PathVariable UUID ruleId,
            @Valid @RequestBody RuleRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Rule updated", ruleService.update(ruleId, request)));
    }

    @DeleteMapping("/{ruleId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID groupId, @PathVariable UUID ruleId) {
        ruleService.delete(ruleId);
        return ResponseEntity.ok(ApiResponse.ok("Rule deleted", null));
    }

    @PatchMapping("/{ruleId}/toggle")
    public ResponseEntity<ApiResponse<RuleResponse>> toggle(
            @PathVariable UUID groupId, @PathVariable UUID ruleId) {
        return ResponseEntity.ok(ApiResponse.ok("Rule toggled", ruleService.toggle(ruleId)));
    }
}
