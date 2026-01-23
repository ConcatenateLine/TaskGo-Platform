// @SuppressWarnings("all")
package com.taskgo.userservice.infrastructure.persistence.mapper;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.*;
import com.taskgo.userservice.infrastructure.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class UserMapper {

    public UserMapper() {
    }

    @SuppressWarnings("null")
    public static User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        
        UserProfile profile = UserProfile.builder()
            .firstName(entity.getFirstName())
            .lastName(entity.getLastName())
            .avatarUrl(entity.getAvatarUrl())
            .phoneNumber(entity.getPhoneNumber())
            .timezone(entity.getTimezone())
            .build();
            
        List<Role> roles = entity.getRoles() != null 
            ? entity.getRoles().stream().map(Role::fromString).toList()
            : new ArrayList<>();
            
        UUID entityId = entity.getId();
        if (entityId == null) {
            entityId = UUID.randomUUID();
        }
        
        return new User(
            UserId.of(entityId),
            Email.of(entity.getEmail()),
            EncryptedPassword.fromHash(entity.getPassword()),
            profile,
            UserStatus.fromString(entity.getStatus()),
            roles,
            entity.getVersion(),
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            entity.getDeletedAt()
        ); 
    }

    public UserEntity toEntity(User user) {
        if (user == null) {
            return null;
        }
        
        UserEntity entity = new UserEntity(
            user.getId().getValue(),
            user.getEmail().getValue(),
            user.getPassword().getValue(),
            user.getProfile() != null ? user.getProfile().getFirstName() : null,
            user.getProfile() != null ? user.getProfile().getLastName() : null,
            user.getProfile() != null ? user.getProfile().getAvatarUrl() : null,
            user.getProfile() != null ? user.getProfile().getPhoneNumber() : null,
            user.getProfile() != null ? user.getProfile().getTimezone() : null,
            user.getStatus().getValue(),
            user.getVersion(),
            user.getCreatedAt(),
            user.getUpdatedAt(),
            user.getDeletedAt(),
            user.getRoles().stream().map(role -> role.getValue()).toList()
        );

        return entity;
    }
}