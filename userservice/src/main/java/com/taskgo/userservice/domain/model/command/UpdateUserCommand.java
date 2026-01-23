package com.taskgo.userservice.domain.model.command;

import com.taskgo.userservice.domain.model.UserProfile;

public record UpdateUserCommand(
    UserProfile profile
) {
    // Factory method to be used by application layer
    public static UpdateUserCommand of(UserProfile profile) {
        return new UpdateUserCommand(profile);
    }
}