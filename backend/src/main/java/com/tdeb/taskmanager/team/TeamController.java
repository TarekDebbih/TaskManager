package com.tdeb.taskmanager.team;

import com.tdeb.taskmanager.team.dto.AddMemberRequest;
import com.tdeb.taskmanager.team.dto.CreateTeamRequest;
import com.tdeb.taskmanager.team.dto.TeamDto;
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
@RequestMapping("/api/teams")
@Tag(name = "Teams", description = "Team management")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping
    public List<TeamDto> list(@AuthenticationPrincipal User current) {
        return teamService.listForUser(current);
    }

    @PostMapping
    public ResponseEntity<TeamDto> create(@Valid @RequestBody CreateTeamRequest req,
                                          @AuthenticationPrincipal User current) {
        return ResponseEntity.ok(teamService.create(req, current));
    }

    @GetMapping("/{id}")
    public TeamDto get(@PathVariable UUID id, @AuthenticationPrincipal User current) {
        return teamService.get(id, current);
    }

    @PostMapping("/{id}/members")
    public TeamDto addMember(@PathVariable UUID id,
                             @Valid @RequestBody AddMemberRequest req,
                             @AuthenticationPrincipal User current) {
        return teamService.addMember(id, req, current);
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable UUID id,
                                             @PathVariable UUID userId,
                                             @AuthenticationPrincipal User current) {
        teamService.removeMember(id, userId, current);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal User current) {
        teamService.delete(id, current);
        return ResponseEntity.noContent().build();
    }
}
