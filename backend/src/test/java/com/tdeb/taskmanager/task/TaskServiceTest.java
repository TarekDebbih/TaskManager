package com.tdeb.taskmanager.task;

import com.tdeb.taskmanager.common.exception.ForbiddenException;
import com.tdeb.taskmanager.task.dto.CreateTaskRequest;
import com.tdeb.taskmanager.task.dto.TaskDto;
import com.tdeb.taskmanager.task.dto.UpdateTaskRequest;
import com.tdeb.taskmanager.team.Team;
import com.tdeb.taskmanager.team.TeamMembershipRepository;
import com.tdeb.taskmanager.team.TeamRepository;
import com.tdeb.taskmanager.user.User;
import com.tdeb.taskmanager.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock TaskRepository taskRepository;
    @Mock TeamRepository teamRepository;
    @Mock TeamMembershipRepository membershipRepository;
    @Mock UserRepository userRepository;

    TaskService taskService;

    User alice;
    User bob;
    Team team;

    @BeforeEach
    void setup() {
        taskService = new TaskService(taskRepository, teamRepository, membershipRepository, userRepository);

        alice = new User();
        alice.setId(UUID.randomUUID());
        alice.setEmail("alice@example.com");
        alice.setFullName("Alice");

        bob = new User();
        bob.setId(UUID.randomUUID());
        bob.setEmail("bob@example.com");
        bob.setFullName("Bob");

        team = new Team();
        team.setId(UUID.randomUUID());
        team.setName("Team");
        team.setOwner(alice);
    }

    @Test
    void createTaskDefaultsStatusAndPriority() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(membershipRepository.existsByTeamIdAndUserId(team.getId(), alice.getId())).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateTaskRequest req = new CreateTaskRequest(team.getId(), "My task", "desc", null, null, null, null);
        TaskDto dto = taskService.create(req, alice);

        assertThat(dto.status()).isEqualTo(TaskStatus.TODO);
        assertThat(dto.priority()).isEqualTo(TaskPriority.MEDIUM);
        assertThat(dto.assignee()).isNull();
    }

    @Test
    void createTaskRejectsNonMember() {
        when(teamRepository.findById(team.getId())).thenReturn(Optional.of(team));
        when(membershipRepository.existsByTeamIdAndUserId(team.getId(), alice.getId())).thenReturn(false);

        CreateTaskRequest req = new CreateTaskRequest(team.getId(), "Title", null, null, null, null, null);
        assertThatThrownBy(() -> taskService.create(req, alice))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void updateClearsAssigneeWhenFlagSet() {
        Task existing = new Task();
        existing.setId(UUID.randomUUID());
        existing.setTeam(team);
        existing.setCreatedBy(alice);
        existing.setAssignee(bob);
        existing.setStatus(TaskStatus.TODO);
        existing.setPriority(TaskPriority.MEDIUM);
        existing.setTitle("T");

        when(taskRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(membershipRepository.existsByTeamIdAndUserId(team.getId(), alice.getId())).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateTaskRequest req = new UpdateTaskRequest(null, null, TaskStatus.DONE, null, null, null, true, false);
        TaskDto dto = taskService.update(existing.getId(), req, alice);

        assertThat(dto.assignee()).isNull();
        assertThat(dto.status()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void updateClearsDueDateWhenFlagSet() {
        Task existing = new Task();
        existing.setId(UUID.randomUUID());
        existing.setTeam(team);
        existing.setCreatedBy(alice);
        existing.setStatus(TaskStatus.TODO);
        existing.setPriority(TaskPriority.MEDIUM);
        existing.setDueDate(LocalDate.now());
        existing.setTitle("T");

        when(taskRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(membershipRepository.existsByTeamIdAndUserId(team.getId(), alice.getId())).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateTaskRequest req = new UpdateTaskRequest(null, null, null, null, null, null, false, true);
        TaskDto dto = taskService.update(existing.getId(), req, alice);

        assertThat(dto.dueDate()).isNull();
    }

    @Test
    void deleteRejectsNonCreatorNonOwner() {
        Task existing = new Task();
        existing.setId(UUID.randomUUID());
        existing.setTeam(team);
        existing.setCreatedBy(alice);
        existing.setStatus(TaskStatus.TODO);
        existing.setPriority(TaskPriority.MEDIUM);
        existing.setTitle("T");

        when(taskRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(membershipRepository.existsByTeamIdAndUserId(team.getId(), bob.getId())).thenReturn(true);

        assertThatThrownBy(() -> taskService.delete(existing.getId(), bob))
                .isInstanceOf(ForbiddenException.class);
    }
}
