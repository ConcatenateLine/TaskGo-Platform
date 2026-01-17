package com.taskgo.taskservice.domain.port;

import com.taskgo.taskservice.domain.model.UserId;

public interface UserValidationPort {
  boolean userExists(UserId userId);
}
