package com.taskgo.userservice.application.service;

import com.taskgo.userservice.domain.exception.UserNotFoundException;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.port.repository.UserWriteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {
    private static final Logger log = LoggerFactory.getLogger(AdminUserService.class);
    
    private final UserWriteRepository userWriteRepository;
    
    public AdminUserService(UserWriteRepository userWriteRepository) {
        this.userWriteRepository = userWriteRepository;
    }
    
    @Transactional
    public void activateUser(String userId) {
        log.info("Activating user: {}", userId);
        
        UserId id = UserId.of(userId);
        var user = userWriteRepository.findById(id);
        
        if (user == null) {
            throw new UserNotFoundException("User not found: " + userId);
        }
        
        user.activate();
        userWriteRepository.save(user);
        
        log.info("Successfully activated user: {}", userId);
    }
    
    @Transactional
    public void suspendUser(String userId) {
        log.info("Suspending user: {}", userId);
        
        UserId id = UserId.of(userId);
        var user = userWriteRepository.findById(id);
        
        if (user == null) {
            throw new UserNotFoundException("User not found: " + userId);
        }
        
        user.suspend();
        userWriteRepository.save(user);
        
        log.info("Successfully suspended user: {}", userId);
    }
}
