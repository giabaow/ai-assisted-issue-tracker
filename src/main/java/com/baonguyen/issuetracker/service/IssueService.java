package com.baonguyen.issuetracker.service;

import com.baonguyen.issuetracker.dto.IssueRequest;
import com.baonguyen.issuetracker.exception.IssueNotFoundException;
import com.baonguyen.issuetracker.model.Issue;
import com.baonguyen.issuetracker.model.Priority;
import com.baonguyen.issuetracker.model.Status;
import com.baonguyen.issuetracker.repository.IssueRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IssueService {

    private final IssueRepository issueRepository;

    public IssueService(IssueRepository issueRepository) {
        this.issueRepository = issueRepository;
    }

    public List<Issue> getAllIssues(Status status, Priority priority) {
        if (status != null && priority != null) {
            return issueRepository.findByStatusAndPriority(status, priority);
        } else if (status != null) {
            return issueRepository.findByStatus(status);
        } else if (priority != null) {
            return issueRepository.findByPriority(priority);
        }
        return issueRepository.findAll();
    }

    public Issue getIssueById(Long id) {
        return issueRepository.findById(id)
                .orElseThrow(() -> new IssueNotFoundException(id));
    }

    public Issue createIssue(IssueRequest request) {
        Issue issue = new Issue(
                request.getTitle(),
                request.getDescription(),
                request.getPriority(),
                request.getStatus(),
                request.getAssignee()
        );
        return issueRepository.save(issue);
    }

    public Issue updateIssue(Long id, IssueRequest request) {
        Issue issue = getIssueById(id);
        issue.setTitle(request.getTitle());
        issue.setDescription(request.getDescription());
        issue.setPriority(request.getPriority());
        issue.setStatus(request.getStatus());
        issue.setAssignee(request.getAssignee());
        return issueRepository.save(issue);
    }

    public void deleteIssue(Long id) {
        Issue issue = getIssueById(id);
        issueRepository.delete(issue);
    }
}
