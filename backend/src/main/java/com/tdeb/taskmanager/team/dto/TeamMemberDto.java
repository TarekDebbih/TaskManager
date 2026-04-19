package com.tdeb.taskmanager.team.dto;

import com.tdeb.taskmanager.team.TeamMembership;
import com.tdeb.taskmanager.team.TeamRole;
import com.tdeb.taskmanager.user.UserDto;

public record TeamMemberDto(UserDto user, TeamRole role) {
    public static TeamMemberDto from(TeamMembership m) {
        return new TeamMemberDto(UserDto.from(m.getUser()), m.getRole());
    }
}
