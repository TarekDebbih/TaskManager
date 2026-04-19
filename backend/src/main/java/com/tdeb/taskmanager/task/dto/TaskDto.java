package com.tdeb.taskmanager.task.dto;

import com.tdeb.taskmanager.task.Task;
import com.tdeb.taskmanager.task.TaskPriority;
import com.tdeb.taskmanager.task.TaskStatus;
import com.tdeb.taskmanager.user.UserDto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TaskDto(
        UUID id,
        UUID teamId,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate,
        UserDto createdBy,
        UserDto assignee,
        Instant createdAt,
        Instant updatedAt
) {
    public static TaskDto from(Task t) {
        return new TaskDto(
                t.getId(),
                t.getTeam().getId(),
                t.getTitle(),
                t.getDescription(),
                t.getStatus(),
                t.getPriority(),
                t.getDueDate(),
                UserDto.from(t.getCreatedBy()),
                t.getAssignee() != null ? UserDto.from(t.getAssignee()) : null,
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
