package com.tdeb.taskmanager.comment;

import com.tdeb.taskmanager.comment.dto.CommentDto;
import com.tdeb.taskmanager.comment.dto.CreateCommentRequest;
import com.tdeb.taskmanager.common.exception.ForbiddenException;
import com.tdeb.taskmanager.common.exception.NotFoundException;
import com.tdeb.taskmanager.task.Task;
import com.tdeb.taskmanager.task.TaskRepository;
import com.tdeb.taskmanager.team.TeamMembershipRepository;
import com.tdeb.taskmanager.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final TeamMembershipRepository membershipRepository;

    public CommentService(CommentRepository commentRepository,
                          TaskRepository taskRepository,
                          TeamMembershipRepository membershipRepository) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.membershipRepository = membershipRepository;
    }

    @Transactional(readOnly = true)
    public List<CommentDto> listForTask(UUID taskId, User currentUser) {
        Task task = requireTask(taskId);
        requireMembership(task, currentUser);
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId).stream()
                .map(CommentDto::from)
                .toList();
    }

    @Transactional
    public CommentDto create(UUID taskId, CreateCommentRequest req, User currentUser) {
        Task task = requireTask(taskId);
        requireMembership(task, currentUser);
        Comment c = new Comment();
        c.setId(UUID.randomUUID());
        c.setTask(task);
        c.setAuthor(currentUser);
        c.setContent(req.content().trim());
        return CommentDto.from(commentRepository.save(c));
    }

    @Transactional
    public void delete(UUID commentId, User currentUser) {
        Comment c = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found"));
        if (!c.getAuthor().getId().equals(currentUser.getId())
                && !c.getTask().getTeam().getOwner().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Only the author or team owner can delete this comment");
        }
        commentRepository.delete(c);
    }

    private Task requireTask(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found"));
    }

    private void requireMembership(Task task, User user) {
        if (!membershipRepository.existsByTeamIdAndUserId(task.getTeam().getId(), user.getId())) {
            throw new ForbiddenException("Not a member of the task's team");
        }
    }
}
