package com.tdeb.taskmanager.task;

import com.tdeb.taskmanager.task.dto.CreateTaskRequest;
import com.tdeb.taskmanager.task.dto.TaskDto;
import com.tdeb.taskmanager.task.dto.UpdateTaskRequest;
import com.tdeb.taskmanager.user.User;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tasks", description = "Task management")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskDto> list(@RequestParam(required = false) UUID teamId,
                              @RequestParam(required = false, defaultValue = "false") boolean mine,
                              @AuthenticationPrincipal User current) {
        if (mine) {
            return taskService.listMine(current);
        }
        if (teamId == null) {
            throw new IllegalArgumentException("Either teamId or mine=true is required");
        }
        return taskService.listForTeam(teamId, current);
    }

    @PostMapping
    public ResponseEntity<TaskDto> create(@Valid @RequestBody CreateTaskRequest req,
                                          @AuthenticationPrincipal User current) {
        return ResponseEntity.ok(taskService.create(req, current));
    }

    @GetMapping("/{id}")
    public TaskDto get(@PathVariable UUID id, @AuthenticationPrincipal User current) {
        return taskService.get(id, current);
    }

    @PatchMapping("/{id}")
    public TaskDto update(@PathVariable UUID id,
                          @Valid @RequestBody UpdateTaskRequest req,
                          @AuthenticationPrincipal User current) {
        return taskService.update(id, req, current);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal User current) {
        taskService.delete(id, current);
        return ResponseEntity.noContent().build();
    }
}
