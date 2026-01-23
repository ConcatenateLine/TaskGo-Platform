package com.taskgo.userservice.domain.model;

public record UserAuthenticated(
    UserId userId,
    Email email,
    java.util.List<Role> roles
) {}