package com.tdeb.taskmanager.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    List<Task> findByTeamIdOrderByCreatedAtDesc(UUID teamId);
    List<Task> findByAssigneeIdOrderByDueDateAscCreatedAtDesc(UUID assigneeId);
}
