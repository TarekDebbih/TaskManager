package com.tdeb.taskmanager.task;

import com.tdeb.taskmanager.common.exception.ForbiddenException;
import com.tdeb.taskmanager.common.exception.NotFoundException;
import com.tdeb.taskmanager.task.dto.CreateTaskRequest;
import com.tdeb.taskmanager.task.dto.TaskDto;
import com.tdeb.taskmanager.task.dto.UpdateTaskRequest;
import com.tdeb.taskmanager.team.Team;
import com.tdeb.taskmanager.team.TeamMembershipRepository;
import com.tdeb.taskmanager.team.TeamRepository;
import com.tdeb.taskmanager.user.User;
import com.tdeb.taskmanager.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TeamRepository teamRepository;
    private final TeamMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository,
                       TeamRepository teamRepository,
                       TeamMembershipRepository membershipRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.teamRepository = teamRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TaskDto create(CreateTaskRequest req, User currentUser) {
        Team team = teamRepository.findById(req.teamId())
                .orElseThrow(() -> new NotFoundException("Team not found"));
        requireMembership(team.getId(), currentUser);

        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setTeam(team);
        task.setTitle(req.title().trim());
        task.setDescription(req.description());
        task.setStatus(req.status() != null ? req.status() : TaskStatus.TODO);
        task.setPriority(req.priority() != null ? req.priority() : TaskPriority.MEDIUM);
        task.setDueDate(req.dueDate());
        task.setCreatedBy(currentUser);

        if (req.assigneeId() != null) {
            requireMembership(team.getId(), req.assigneeId());
            task.setAssignee(userRepository.findById(req.assigneeId())
                    .orElseThrow(() -> new NotFoundException("Assignee not found")));
        }

        return TaskDto.from(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskDto> listForTeam(UUID teamId, User currentUser) {
        requireMembership(teamId, currentUser);
        return taskRepository.findByTeamIdOrderByCreatedAtDesc(teamId).stream()
                .map(TaskDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskDto> listMine(User currentUser) {
        return taskRepository.findByAssigneeIdOrderByDueDateAscCreatedAtDesc(currentUser.getId()).stream()
                .map(TaskDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskDto get(UUID taskId, User currentUser) {
        Task task = requireTask(taskId);
        requireMembership(task.getTeam().getId(), currentUser);
        return TaskDto.from(task);
    }

    @Transactional
    public TaskDto update(UUID taskId, UpdateTaskRequest req, User currentUser) {
        Task task = requireTask(taskId);
        requireMembership(task.getTeam().getId(), currentUser);

        if (req.title() != null) task.setTitle(req.title().trim());
        if (req.description() != null) task.setDescription(req.description());
        if (req.status() != null) task.setStatus(req.status());
        if (req.priority() != null) task.setPriority(req.priority());

        if (req.clearDueDate()) {
            task.setDueDate(null);
        } else if (req.dueDate() != null) {
            task.setDueDate(req.dueDate());
        }

        if (req.clearAssignee()) {
            task.setAssignee(null);
        } else if (req.assigneeId() != null) {
            requireMembership(task.getTeam().getId(), req.assigneeId());
            task.setAssignee(userRepository.findById(req.assigneeId())
                    .orElseThrow(() -> new NotFoundException("Assignee not found")));
        }

        return TaskDto.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(UUID taskId, User currentUser) {
        Task task = requireTask(taskId);
        requireMembership(task.getTeam().getId(), currentUser);
        boolean isCreator = task.getCreatedBy().getId().equals(currentUser.getId());
        boolean isTeamOwner = task.getTeam().getOwner().getId().equals(currentUser.getId());
        if (!isCreator && !isTeamOwner) {
            throw new ForbiddenException("Only the task creator or team owner can delete this task");
        }
        taskRepository.delete(task);
    }

    private Task requireTask(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task not found"));
    }

    private void requireMembership(UUID teamId, User user) {
        requireMembership(teamId, user.getId());
    }

    private void requireMembership(UUID teamId, UUID userId) {
        if (!membershipRepository.existsByTeamIdAndUserId(teamId, userId)) {
            throw new ForbiddenException("Not a member of the target team");
        }
    }
}
