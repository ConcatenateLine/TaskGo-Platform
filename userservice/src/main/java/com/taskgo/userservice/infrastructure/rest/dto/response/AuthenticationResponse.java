package com.taskgo.userservice.infrastructure.rest.dto.response;

import java.util.List;
import java.util.UUID;

public record AuthenticationResponse(
    UUID userId,
    String email,
    List<String> roles,
    String token
) {}