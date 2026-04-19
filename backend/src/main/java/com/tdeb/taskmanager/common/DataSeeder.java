package com.tdeb.taskmanager.common;

import com.tdeb.taskmanager.task.Task;
import com.tdeb.taskmanager.task.TaskPriority;
import com.tdeb.taskmanager.task.TaskRepository;
import com.tdeb.taskmanager.task.TaskStatus;
import com.tdeb.taskmanager.team.Team;
import com.tdeb.taskmanager.team.TeamMembership;
import com.tdeb.taskmanager.team.TeamRepository;
import com.tdeb.taskmanager.team.TeamRole;
import com.tdeb.taskmanager.user.User;
import com.tdeb.taskmanager.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Configuration
@Profile("dev")
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true", matchIfMissing = false)
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    public ApplicationRunner seedData(UserRepository userRepository,
                                      TeamRepository teamRepository,
                                      TaskRepository taskRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> seed(userRepository, teamRepository, taskRepository, passwordEncoder);
    }

    @Transactional
    void seed(UserRepository userRepository,
              TeamRepository teamRepository,
              TaskRepository taskRepository,
              PasswordEncoder passwordEncoder) {
        if (userRepository.count() > 0) {
            log.info("Seed skipped: users already present");
            return;
        }

        log.info("Seeding dev data...");

        User alice = createUser("alice@example.com", "Alice Martin", passwordEncoder.encode("password123"));
        User bob = createUser("bob@example.com", "Bob Dupont", passwordEncoder.encode("password123"));
        User carol = createUser("carol@example.com", "Carol Nguyen", passwordEncoder.encode("password123"));
        userRepository.saveAll(List.of(alice, bob, carol));

        Team team = new Team();
        team.setId(UUID.randomUUID());
        team.setName("Dream Team");
        team.setDescription("Équipe de démonstration pour TDEB Task Manager");
        team.setOwner(alice);

        team.getMemberships().add(membership(team, alice, TeamRole.OWNER));
        team.getMemberships().add(membership(team, bob, TeamRole.MEMBER));
        team.getMemberships().add(membership(team, carol, TeamRole.MEMBER));
        teamRepository.save(team);

        taskRepository.saveAll(List.of(
                createTask(team, alice, bob, "Maquetter le dashboard",
                        "Proposer 2 variantes : liste dense et Kanban.",
                        TaskStatus.IN_PROGRESS, TaskPriority.HIGH, LocalDate.now().plusDays(3)),
                createTask(team, alice, carol, "Écrire les tests d'intégration auth",
                        "Couvrir register, login, refresh token invalide, token expiré.",
                        TaskStatus.TODO, TaskPriority.MEDIUM, LocalDate.now().plusDays(7)),
                createTask(team, bob, alice, "Préparer la rétrospective sprint",
                        "Collecter les feedbacks et préparer le support visuel.",
                        TaskStatus.TODO, TaskPriority.LOW, null),
                createTask(team, carol, null, "Rédiger la FAQ utilisateur",
                        "Couvrir : création compte, assignation tâche, commentaires.",
                        TaskStatus.DONE, TaskPriority.LOW, LocalDate.now().minusDays(1))
        ));

        log.info("Seed complete: 3 users, 1 team, 4 tasks");
    }

    private User createUser(String email, String fullName, String passwordHash) {
        User u = new User();
        u.setId(UUID.randomUUID());
        u.setEmail(email);
        u.setFullName(fullName);
        u.setPasswordHash(passwordHash);
        return u;
    }

    private TeamMembership membership(Team team, User user, TeamRole role) {
        TeamMembership m = new TeamMembership();
        m.setId(UUID.randomUUID());
        m.setTeam(team);
        m.setUser(user);
        m.setRole(role);
        return m;
    }

    private Task createTask(Team team, User creator, User assignee, String title, String description,
                            TaskStatus status, TaskPriority priority, LocalDate dueDate) {
        Task t = new Task();
        t.setId(UUID.randomUUID());
        t.setTeam(team);
        t.setCreatedBy(creator);
        t.setAssignee(assignee);
        t.setTitle(title);
        t.setDescription(description);
        t.setStatus(status);
        t.setPriority(priority);
        t.setDueDate(dueDate);
        return t;
    }
}
