package com.taskgo.userservice.domain.port;

import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;

public interface UserValidationPort {
    void validateUserExists(UserId userId);
    void validateEmailUniqueness(Email email);
}