package com.baonguyen.issuetracker.dto;

import com.baonguyen.issuetracker.model.Issue;
import com.baonguyen.issuetracker.model.Priority;
import com.baonguyen.issuetracker.model.Status;

import java.time.LocalDateTime;

public class IssueResponse {

    private Long id;
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private String assignee;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public IssueResponse() {
    }

    public static IssueResponse fromEntity(Issue issue) {
        IssueResponse response = new IssueResponse();
        response.id = issue.getId();
        response.title = issue.getTitle();
        response.description = issue.getDescription();
        response.priority = issue.getPriority();
        response.status = issue.getStatus();
        response.assignee = issue.getAssignee();
        response.createdAt = issue.getCreatedAt();
        response.updatedAt = issue.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public Status getStatus() {
        return status;
    }

    public String getAssignee() {
        return assignee;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
