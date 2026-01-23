package com.taskgo.userservice.application.command;

import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserProfile;
import com.taskgo.userservice.domain.model.Role;

import java.util.List;

public record CreateAdminUserCommand(
    Email email,
    String password,
    UserProfile profile,
    List<Role> roles
) {
    public CreateAdminUserCommand {
        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("Roles cannot be empty for admin user creation");
        }
        if (!roles.contains(Role.ADMIN)) {
            throw new IllegalArgumentException("Admin role is required for admin user creation");
        }
    }
}
