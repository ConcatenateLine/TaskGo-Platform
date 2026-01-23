package com.taskgo.userservice.domain.model;

import java.util.List;

public record UserCriteria(
    Email email,
    UserProfile profile,
    UserStatus status,
    List<Role> roles,
    Long version
) {
}

