package com.taskgo.userservice.domain.model.command;

import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.EncryptedPassword;
import com.taskgo.userservice.domain.model.UserProfile;

public record CreateUserCommand(
    Email email,
    EncryptedPassword password,
    UserProfile profile
) {
    // Factory method to be used by application layer
    public static CreateUserCommand of(Email email, EncryptedPassword password, UserProfile profile) {
        return new CreateUserCommand(email, password, profile);
    }
}