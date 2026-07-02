package com.baonguyen.issuetracker.repository;

import com.baonguyen.issuetracker.model.Issue;
import com.baonguyen.issuetracker.model.Priority;
import com.baonguyen.issuetracker.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByStatus(Status status);

    List<Issue> findByPriority(Priority priority);

    List<Issue> findByStatusAndPriority(Status status, Priority priority);
}
