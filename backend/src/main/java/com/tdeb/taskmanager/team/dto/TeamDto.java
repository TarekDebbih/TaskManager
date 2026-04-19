package com.tdeb.taskmanager.team.dto;

import com.tdeb.taskmanager.team.Team;
import com.tdeb.taskmanager.user.UserDto;

import java.util.List;
import java.util.UUID;

public record TeamDto(UUID id, String name, String description, UserDto owner, List<TeamMemberDto> members) {
    public static TeamDto from(Team team) {
        List<TeamMemberDto> members = team.getMemberships().stream()
                .map(TeamMemberDto::from)
                .toList();
        return new TeamDto(team.getId(), team.getName(), team.getDescription(), UserDto.from(team.getOwner()), members);
    }
}
