package com.taskgo.userservice.infrastructure.messaging.configuration;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;

@Configuration
public class RabbitMQConfiguration {
    
    public static final String USER_EXCHANGE = "user-exchange";
    public static final String USER_CREATED_QUEUE = "user-created-queue";
    public static final String USER_UPDATED_QUEUE = "user-updated-queue";
    public static final String USER_DELETED_QUEUE = "user-deleted-queue";
    public static final String USER_AUTHENTICATED_QUEUE = "user-authenticated-queue";
    public static final String PASSWORD_CHANGED_QUEUE = "password-changed-queue";
    public static final String USER_STATUS_CHANGED_QUEUE = "user-status-changed-queue";
    
    public static final String USER_CREATED_ROUTING_KEY = "user.created";
    public static final String USER_UPDATED_ROUTING_KEY = "user.updated";
    public static final String USER_DELETED_ROUTING_KEY = "user.deleted";
    public static final String USER_AUTHENTICATED_ROUTING_KEY = "user.authenticated";
    public static final String PASSWORD_CHANGED_ROUTING_KEY = "password.changed";
    public static final String USER_STATUS_CHANGED_ROUTING_KEY = "user.status.changed";
    
    @Bean
    public TopicExchange userExchange() {
        return new TopicExchange(USER_EXCHANGE, true, false);
    }
    
    @Bean
    public Queue userCreatedQueue() {
        return QueueBuilder.durable(USER_CREATED_QUEUE).build();
    }
    
    @Bean
    public Queue userUpdatedQueue() {
        return QueueBuilder.durable(USER_UPDATED_QUEUE).build();
    }
    
    @Bean
    public Queue userDeletedQueue() {
        return QueueBuilder.durable(USER_DELETED_QUEUE).build();
    }
    
    @Bean
    public Queue userAuthenticatedQueue() {
        return QueueBuilder.durable(USER_AUTHENTICATED_QUEUE).build();
    }
    
    @Bean
    public Queue passwordChangedQueue() {
        return QueueBuilder.durable(PASSWORD_CHANGED_QUEUE).build();
    }
    
    @Bean
    public Queue userStatusChangedQueue() {
        return QueueBuilder.durable(USER_STATUS_CHANGED_QUEUE).build();
    }
    
    @Bean
    public Binding userCreatedBinding() {
        return BindingBuilder.bind(userCreatedQueue())
                .to(userExchange())
                .with(USER_CREATED_ROUTING_KEY);
    }
    
    @Bean
    public Binding userUpdatedBinding() {
        return BindingBuilder.bind(userUpdatedQueue())
                .to(userExchange())
                .with(USER_UPDATED_ROUTING_KEY);
    }
    
    @Bean
    public Binding userDeletedBinding() {
        return BindingBuilder.bind(userDeletedQueue())
                .to(userExchange())
                .with(USER_DELETED_ROUTING_KEY);
    }
    
    @Bean
    public Binding userAuthenticatedBinding() {
        return BindingBuilder.bind(userAuthenticatedQueue())
                .to(userExchange())
                .with(USER_AUTHENTICATED_ROUTING_KEY);
    }
    
    @Bean
    public Binding passwordChangedBinding() {
        return BindingBuilder.bind(passwordChangedQueue())
                .to(userExchange())
                .with(PASSWORD_CHANGED_ROUTING_KEY);
    }
    
    @Bean
    public Binding userStatusChangedBinding() {
        return BindingBuilder.bind(userStatusChangedQueue())
                .to(userExchange())
                .with(USER_STATUS_CHANGED_ROUTING_KEY);
    }
    
    @Bean
    @NonNull
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(@NonNull ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        
        // Enable publisher confirms and returns for modern Spring Boot
        if (connectionFactory instanceof CachingConnectionFactory) {
            CachingConnectionFactory cachingConnectionFactory = (CachingConnectionFactory) connectionFactory;
            cachingConnectionFactory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
            cachingConnectionFactory.setPublisherReturns(true);
        }
        
        return rabbitTemplate;
    }
    
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            @NonNull ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        return factory;
    }
}