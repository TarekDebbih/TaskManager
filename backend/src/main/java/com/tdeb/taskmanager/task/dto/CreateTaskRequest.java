package com.tdeb.taskmanager.task.dto;

import com.tdeb.taskmanager.task.TaskPriority;
import com.tdeb.taskmanager.task.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CreateTaskRequest(
        @NotNull UUID teamId,
        @NotBlank @Size(min = 2, max = 180) String title,
        @Size(max = 2000) String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate,
        UUID assigneeId
) {}
