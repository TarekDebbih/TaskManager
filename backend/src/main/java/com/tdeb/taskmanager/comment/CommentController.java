package com.tdeb.taskmanager.comment;

import com.tdeb.taskmanager.comment.dto.CommentDto;
import com.tdeb.taskmanager.comment.dto.CreateCommentRequest;
import com.tdeb.taskmanager.user.User;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@Tag(name = "Comments", description = "Task comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/tasks/{taskId}/comments")
    public List<CommentDto> list(@PathVariable UUID taskId, @AuthenticationPrincipal User current) {
        return commentService.listForTask(taskId, current);
    }

    @PostMapping("/tasks/{taskId}/comments")
    public ResponseEntity<CommentDto> create(@PathVariable UUID taskId,
                                             @Valid @RequestBody CreateCommentRequest req,
                                             @AuthenticationPrincipal User current) {
        return ResponseEntity.ok(commentService.create(taskId, req, current));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal User current) {
        commentService.delete(id, current);
        return ResponseEntity.noContent().build();
    }
}
