package com.taskgo.userservice.infrastructure.rest.mapper;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserAuthenticated;
import com.taskgo.userservice.domain.model.Role;
import com.taskgo.userservice.domain.model.command.CreateUserCommand;
import com.taskgo.userservice.domain.model.command.UpdateUserCommand;
import com.taskgo.userservice.infrastructure.rest.dto.response.UserResponse;
import com.taskgo.userservice.infrastructure.rest.dto.response.AuthenticationResponse;
import com.taskgo.userservice.infrastructure.rest.dto.request.CreateUserRequest;
import com.taskgo.userservice.infrastructure.rest.dto.request.UpdateUserRequest;
import com.taskgo.userservice.infrastructure.security.service.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserRestMapper {
    
    private final PasswordEncoder passwordEncoder;
    
    public UserRestMapper(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    
    public UserResponse toResponse(User user) {
        return new UserResponse(
            user.getId().getValue(),
            user.getEmail().getValue(),
            user.getProfile().getFirstName(),
            user.getProfile().getLastName(),
            user.getProfile().getAvatarUrl(),
            user.getProfile().getPhoneNumber(),
            user.getProfile().getTimezone(),
            user.getStatus().getValue(),
            user.getRoles().stream().map(Role::getValue).toList(),
            user.getVersion(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
    
    public AuthenticationResponse toAuthenticationResponse(UserAuthenticated authenticated, String token) {
        return new AuthenticationResponse(
            authenticated.userId().getValue(),
            authenticated.email().getValue(),
            authenticated.roles().stream().map(Role::getValue).toList(),
            token
        );
    }
    
    public CreateUserCommand toCreateUserCommand(CreateUserRequest request) {
        // Validate password before creating command
        com.taskgo.userservice.domain.service.PasswordValidator passwordValidator = 
            new com.taskgo.userservice.domain.service.PasswordValidator(
                8, true, true, true, true
            );
        passwordValidator.validate(request.password());
        
        return new CreateUserCommand(
            com.taskgo.userservice.domain.model.Email.of(request.email()),
            com.taskgo.userservice.domain.model.EncryptedPassword.of(passwordEncoder.encode(request.password())),
            com.taskgo.userservice.domain.model.UserProfile.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .avatarUrl(request.avatarUrl())
                .phoneNumber(request.phoneNumber())
                .timezone(request.timezone())
                .build()
        );
    }
    
    public UpdateUserCommand toUpdateUserCommand(UpdateUserRequest request) {
        return new UpdateUserCommand(
            com.taskgo.userservice.domain.model.UserProfile.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .avatarUrl(request.avatarUrl())
                .phoneNumber(request.phoneNumber())
                .timezone(request.timezone())
                .build()
        );
    }
    

}