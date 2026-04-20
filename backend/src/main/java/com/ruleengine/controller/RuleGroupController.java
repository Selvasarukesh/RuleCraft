package com.ruleengine.controller;

import com.ruleengine.dto.*;
import com.ruleengine.service.RuleGroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/groups")
@RequiredArgsConstructor
public class RuleGroupController {

    private final RuleGroupService groupService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RuleGroupResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(groupService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RuleGroupResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(groupService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RuleGroupResponse>> create(@Valid @RequestBody RuleGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.ok("Group created", groupService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RuleGroupResponse>> update(
            @PathVariable UUID id, @Valid @RequestBody RuleGroupRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Group updated", groupService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        groupService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Group deleted", null));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<RuleGroupResponse>> toggle(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok("Group toggled", groupService.toggle(id)));
    }
}
