package com.tdeb.taskmanager.comment.dto;

import com.tdeb.taskmanager.comment.Comment;
import com.tdeb.taskmanager.user.UserDto;

import java.time.Instant;
import java.util.UUID;

public record CommentDto(UUID id, UUID taskId, String content, UserDto author, Instant createdAt) {
    public static CommentDto from(Comment c) {
        return new CommentDto(c.getId(), c.getTask().getId(), c.getContent(), UserDto.from(c.getAuthor()), c.getCreatedAt());
    }
}
