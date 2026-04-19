package com.tdeb.taskmanager.auth.dto;

import com.tdeb.taskmanager.user.UserDto;

public record AuthResponse(String token, long expiresInMs, UserDto user) {}
