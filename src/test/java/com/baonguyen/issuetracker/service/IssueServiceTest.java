package com.baonguyen.issuetracker.service;

import com.baonguyen.issuetracker.dto.IssueRequest;
import com.baonguyen.issuetracker.exception.IssueNotFoundException;
import com.baonguyen.issuetracker.model.Issue;
import com.baonguyen.issuetracker.model.Priority;
import com.baonguyen.issuetracker.model.Status;
import com.baonguyen.issuetracker.repository.IssueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for IssueService.
 *
 * Note: the "update on non-existent issue throws" case below was originally
 * missing from this suite. It was added after an AI-assisted review flagged
 * that updateIssue() delegates to getIssueById() but had no test asserting
 * that the 404 path is actually exercised. See README's AI-Assisted
 * Development Log for details.
 */
@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock
    private IssueRepository issueRepository;

    @InjectMocks
    private IssueService issueService;

    private Issue sampleIssue;

    @BeforeEach
    void setUp() {
        sampleIssue = new Issue("Login button broken", "Button does not respond on Safari",
                Priority.HIGH, Status.OPEN, "bao");
        sampleIssue.setId(1L);
    }

    @Test
    void getAllIssues_noFilters_returnsAll() {
        when(issueRepository.findAll()).thenReturn(List.of(sampleIssue));

        List<Issue> result = issueService.getAllIssues(null, null);

        assertEquals(1, result.size());
        verify(issueRepository).findAll();
        verify(issueRepository, never()).findByStatus(any());
    }

    @Test
    void getAllIssues_statusFilter_delegatesToFindByStatus() {
        when(issueRepository.findByStatus(Status.OPEN)).thenReturn(List.of(sampleIssue));

        List<Issue> result = issueService.getAllIssues(Status.OPEN, null);

        assertEquals(1, result.size());
        verify(issueRepository).findByStatus(Status.OPEN);
    }

    @Test
    void getAllIssues_statusAndPriorityFilter_delegatesToCombinedQuery() {
        when(issueRepository.findByStatusAndPriority(Status.OPEN, Priority.HIGH))
                .thenReturn(List.of(sampleIssue));

        List<Issue> result = issueService.getAllIssues(Status.OPEN, Priority.HIGH);

        assertEquals(1, result.size());
        verify(issueRepository).findByStatusAndPriority(Status.OPEN, Priority.HIGH);
    }

    @Test
    void getIssueById_found_returnsIssue() {
        when(issueRepository.findById(1L)).thenReturn(Optional.of(sampleIssue));

        Issue result = issueService.getIssueById(1L);

        assertEquals("Login button broken", result.getTitle());
    }

    @Test
    void getIssueById_notFound_throwsException() {
        when(issueRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IssueNotFoundException.class, () -> issueService.getIssueById(99L));
    }

    @Test
    void createIssue_savesAndReturnsIssue() {
        IssueRequest request = new IssueRequest();
        request.setTitle("New bug");
        request.setDescription("Something broke");
        request.setPriority(Priority.MEDIUM);
        request.setStatus(Status.OPEN);
        request.setAssignee("bao");

        when(issueRepository.save(any(Issue.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Issue result = issueService.createIssue(request);

        assertEquals("New bug", result.getTitle());
        assertEquals(Priority.MEDIUM, result.getPriority());
        verify(issueRepository).save(any(Issue.class));
    }

    @Test
    void updateIssue_existingIssue_updatesFields() {
        when(issueRepository.findById(1L)).thenReturn(Optional.of(sampleIssue));
        when(issueRepository.save(any(Issue.class))).thenAnswer(invocation -> invocation.getArgument(0));

        IssueRequest request = new IssueRequest();
        request.setTitle("Login button fixed");
        request.setDescription("Resolved on Safari 17");
        request.setPriority(Priority.HIGH);
        request.setStatus(Status.RESOLVED);
        request.setAssignee("bao");

        Issue result = issueService.updateIssue(1L, request);

        assertEquals("Login button fixed", result.getTitle());
        assertEquals(Status.RESOLVED, result.getStatus());
    }

    @Test
    void updateIssue_nonExistentIssue_throwsIssueNotFoundException() {
        when(issueRepository.findById(42L)).thenReturn(Optional.empty());

        IssueRequest request = new IssueRequest();
        request.setTitle("Doesn't matter");
        request.setPriority(Priority.LOW);
        request.setStatus(Status.OPEN);

        assertThrows(IssueNotFoundException.class, () -> issueService.updateIssue(42L, request));
        verify(issueRepository, never()).save(any());
    }

    @Test
    void deleteIssue_existingIssue_deletesIt() {
        when(issueRepository.findById(1L)).thenReturn(Optional.of(sampleIssue));

        issueService.deleteIssue(1L);

        verify(issueRepository).delete(sampleIssue);
    }
}
