package com.tdeb.taskmanager.team.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTeamRequest(
        @NotBlank @Size(min = 2, max = 120) String name,
        @Size(max = 500) String description
) {}
