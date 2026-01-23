package com.taskgo.userservice.infrastructure.rest.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String email,
    String firstName,
    String lastName,
    String avatarUrl,
    String phoneNumber,
    String timezone,
    String status,
    List<String> roles,
    Long version,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}