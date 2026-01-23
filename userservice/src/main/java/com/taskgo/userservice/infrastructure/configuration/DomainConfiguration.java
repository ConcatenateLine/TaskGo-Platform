package com.taskgo.userservice.infrastructure.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfiguration {

    @Bean
    public com.taskgo.userservice.domain.service.PasswordValidator passwordValidator() {
        return new com.taskgo.userservice.domain.service.PasswordValidator(
            8,      // minLength
            true,   // requireUppercase
            true,   // requireLowercase
            true,   // requireDigits
            true    // requireSpecial
        );
    }

    @Bean
    public com.taskgo.userservice.domain.service.CreateUserUseCase createUserUseCase(
            com.taskgo.userservice.domain.port.repository.UserWriteRepository userWriter) {
        return new com.taskgo.userservice.domain.service.CreateUserUseCase(userWriter);
    }

    @Bean
    public com.taskgo.userservice.domain.service.UpdateUserUseCase updateUserUseCase(
            com.taskgo.userservice.domain.port.repository.UserReadRepository userReader,
            com.taskgo.userservice.domain.port.repository.UserWriteRepository userWriter) {
        return new com.taskgo.userservice.domain.service.UpdateUserUseCase(userReader, userWriter);
    }

    @Bean
    public com.taskgo.userservice.domain.service.AuthenticateUserUseCase authenticateUserUseCase(
            com.taskgo.userservice.domain.port.repository.UserReadRepository userReader) {
        return new com.taskgo.userservice.domain.service.AuthenticateUserUseCase(userReader);
    }

    @Bean
    public com.taskgo.userservice.domain.service.ChangePasswordUseCase changePasswordUseCase(
            com.taskgo.userservice.domain.port.repository.UserReadRepository userReadRepository,
            com.taskgo.userservice.domain.port.repository.UserWriteRepository userWriteRepository,
            com.taskgo.userservice.domain.service.PasswordValidator passwordValidator,
            com.taskgo.userservice.infrastructure.security.service.PasswordEncoder passwordEncoder) {
        return new com.taskgo.userservice.domain.service.ChangePasswordUseCase(userReadRepository, userWriteRepository, passwordValidator, passwordEncoder);
    }

    @Bean
    public com.taskgo.userservice.domain.service.DeleteUserUseCase deleteUserUseCase(
            com.taskgo.userservice.domain.port.repository.UserReadRepository userReadRepository,
            com.taskgo.userservice.domain.port.repository.UserWriteRepository userWriteRepository) {
        return new com.taskgo.userservice.domain.service.DeleteUserUseCase(userReadRepository, userWriteRepository);
    }
}