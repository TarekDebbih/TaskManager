package com.tdeb.taskmanager.team;

import com.tdeb.taskmanager.common.exception.ConflictException;
import com.tdeb.taskmanager.common.exception.ForbiddenException;
import com.tdeb.taskmanager.common.exception.NotFoundException;
import com.tdeb.taskmanager.team.dto.AddMemberRequest;
import com.tdeb.taskmanager.team.dto.CreateTeamRequest;
import com.tdeb.taskmanager.team.dto.TeamDto;
import com.tdeb.taskmanager.user.User;
import com.tdeb.taskmanager.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public TeamService(TeamRepository teamRepository,
                       TeamMembershipRepository membershipRepository,
                       UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TeamDto create(CreateTeamRequest req, User currentUser) {
        Team team = new Team();
        team.setId(UUID.randomUUID());
        team.setName(req.name().trim());
        team.setDescription(req.description());
        team.setOwner(currentUser);

        TeamMembership ownerMembership = new TeamMembership();
        ownerMembership.setId(UUID.randomUUID());
        ownerMembership.setTeam(team);
        ownerMembership.setUser(currentUser);
        ownerMembership.setRole(TeamRole.OWNER);
        team.getMemberships().add(ownerMembership);

        teamRepository.save(team);
        return TeamDto.from(team);
    }

    @Transactional(readOnly = true)
    public List<TeamDto> listForUser(User currentUser) {
        return teamRepository.findAllByMember(currentUser.getId()).stream()
                .map(TeamDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TeamDto get(UUID teamId, User currentUser) {
        Team team = requireTeam(teamId);
        requireMembership(team, currentUser);
        return TeamDto.from(team);
    }

    @Transactional
    public TeamDto addMember(UUID teamId, AddMemberRequest req, User currentUser) {
        Team team = requireTeam(teamId);
        requireOwner(team, currentUser);

        if (membershipRepository.existsByTeamIdAndUserId(teamId, req.userId())) {
            throw new ConflictException("User is already a member");
        }
        User user = userRepository.findById(req.userId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        TeamMembership m = new TeamMembership();
        m.setId(UUID.randomUUID());
        m.setTeam(team);
        m.setUser(user);
        m.setRole(TeamRole.MEMBER);
        team.getMemberships().add(m);
        membershipRepository.save(m);
        return TeamDto.from(team);
    }

    @Transactional
    public void removeMember(UUID teamId, UUID userId, User currentUser) {
        Team team = requireTeam(teamId);
        requireOwner(team, currentUser);
        if (team.getOwner().getId().equals(userId)) {
            throw new ConflictException("Cannot remove the team owner");
        }
        TeamMembership m = membershipRepository.findByTeamIdAndUserId(teamId, userId)
                .orElseThrow(() -> new NotFoundException("Membership not found"));
        membershipRepository.delete(m);
    }

    @Transactional
    public void delete(UUID teamId, User currentUser) {
        Team team = requireTeam(teamId);
        requireOwner(team, currentUser);
        teamRepository.delete(team);
    }

    private Team requireTeam(UUID id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Team not found"));
    }

    private void requireMembership(Team team, User user) {
        boolean isMember = team.getMemberships().stream()
                .anyMatch(m -> m.getUser().getId().equals(user.getId()));
        if (!isMember) {
            throw new ForbiddenException("You are not a member of this team");
        }
    }

    private void requireOwner(Team team, User user) {
        if (!team.getOwner().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the team owner can perform this action");
        }
    }
}
