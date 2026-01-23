package com.taskgo.userservice.application.query;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserStatus;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.model.UserCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListUsersHandler {
    private final UserReadRepository userReadRepository;
    
    public ListUsersHandler(UserReadRepository userReadRepository) {
        this.userReadRepository = userReadRepository;
    }
    
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public Page<User> handle(String email, String status, Integer page, Integer size, String sortBy, String sortDirection) {
        Pageable pageable = PageRequest.of(
            page != null ? page : 0,
            size != null ? size : 20,
            getSort(sortBy, sortDirection)
        );
        
        UserCriteria criteria = createCriteria(email, status);
        return userReadRepository.findByCriteria(criteria, pageable);
    }
    
    private UserCriteria createCriteria(String emailStr, String statusStr) {
        Email email = null;
        try {
            if (emailStr != null && !emailStr.trim().isEmpty()) {
                email = Email.of(emailStr);
            }
        } catch (IllegalArgumentException e) {
            // Invalid email format, treat as null
            email = null;
        }
        
        UserStatus status = null;
        try {
            if (statusStr != null && !statusStr.trim().isEmpty()) {
                status = UserStatus.fromString(statusStr);
            }
        } catch (IllegalArgumentException e) {
            // Invalid status, treat as null
            status = null;
        }
        
        return new UserCriteria(
            email,
            null, // profile - not implemented in request DTO
            status,
            null, // roles - not implemented in request DTO
            null  // version - not implemented in request DTO
        );
    }
    
    private org.springframework.data.domain.Sort getSort(String sortBy, String sortDirection) {
        if (sortBy == null || sortBy.trim().isEmpty()) {
            return org.springframework.data.domain.Sort.by("createdAt").descending();
        }
        
        org.springframework.data.domain.Sort.Direction direction = 
            "asc".equalsIgnoreCase(sortDirection) ? 
                org.springframework.data.domain.Sort.Direction.ASC : 
                org.springframework.data.domain.Sort.Direction.DESC;

        return org.springframework.data.domain.Sort.by(direction, sortBy);
    }
}