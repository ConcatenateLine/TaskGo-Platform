package com.taskgo.userservice.application;

import com.taskgo.userservice.application.command.CreateUserHandler;
import com.taskgo.userservice.application.command.AuthenticateUserHandler;
import com.taskgo.userservice.application.command.UpdateUserHandler;
import com.taskgo.userservice.application.query.GetUserHandler;
import com.taskgo.userservice.application.query.ListUsersHandler;
import com.taskgo.userservice.application.service.OutboxReplayService;
import com.taskgo.userservice.domain.service.CreateUserUseCase;
import com.taskgo.userservice.domain.service.UpdateUserUseCase;
import com.taskgo.userservice.domain.port.event.UserEventPublisher;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.port.repository.OutboxRepository;
import com.taskgo.userservice.infrastructure.security.service.InfrastructureAuthenticationService;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties(AppSecurityProperties.class)
@Configuration
public class ApplicationConfiguration {
    
    // Command Handlers
    @Bean
    public CreateUserHandler createUserHandler(CreateUserUseCase createUserUseCase, 
                                          UserEventPublisher eventPublisher) {
        return new CreateUserHandler(createUserUseCase, eventPublisher);
    }
    
    @Bean
    public AuthenticateUserHandler authenticateUserHandler(InfrastructureAuthenticationService infrastructureAuthenticationService) {
        return new AuthenticateUserHandler(infrastructureAuthenticationService);
    }
    
    @Bean
    public UpdateUserHandler updateUserHandler(UpdateUserUseCase updateUserUseCase) {
        return new UpdateUserHandler(updateUserUseCase);
    }
    
    // Query Handlers
    @Bean
    public GetUserHandler getUserHandler(UserReadRepository userReadRepository) {
        return new GetUserHandler(userReadRepository);
    }
    
    @Bean
    public ListUsersHandler listUsersHandler(UserReadRepository userReadRepository) {
        return new ListUsersHandler(userReadRepository);
    }
    
    // Application Services
    @Bean
    public OutboxReplayService outboxReplayService(UserEventPublisher eventPublisher,
                                                  OutboxRepository outboxRepository) {
        return new OutboxReplayService(eventPublisher, outboxRepository);
    }
}