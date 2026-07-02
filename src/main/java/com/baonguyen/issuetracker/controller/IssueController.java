package com.baonguyen.issuetracker.controller;

import com.baonguyen.issuetracker.dto.IssueRequest;
import com.baonguyen.issuetracker.dto.IssueResponse;
import com.baonguyen.issuetracker.model.Issue;
import com.baonguyen.issuetracker.model.Priority;
import com.baonguyen.issuetracker.model.Status;
import com.baonguyen.issuetracker.service.IssueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping
    public ResponseEntity<List<IssueResponse>> getAllIssues(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Priority priority) {
        List<IssueResponse> issues = issueService.getAllIssues(status, priority).stream()
                .map(IssueResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(issues);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IssueResponse> getIssueById(@PathVariable Long id) {
        Issue issue = issueService.getIssueById(id);
        return ResponseEntity.ok(IssueResponse.fromEntity(issue));
    }

    @PostMapping
    public ResponseEntity<IssueResponse> createIssue(@Valid @RequestBody IssueRequest request) {
        Issue created = issueService.createIssue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(IssueResponse.fromEntity(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IssueResponse> updateIssue(@PathVariable Long id,
                                                       @Valid @RequestBody IssueRequest request) {
        Issue updated = issueService.updateIssue(id, request);
        return ResponseEntity.ok(IssueResponse.fromEntity(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIssue(@PathVariable Long id) {
        issueService.deleteIssue(id);
        return ResponseEntity.noContent().build();
    }
}
