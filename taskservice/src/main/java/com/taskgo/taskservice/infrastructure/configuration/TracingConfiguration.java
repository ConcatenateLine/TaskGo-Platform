package com.taskgo.taskservice.infrastructure.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.taskgo.taskservice.infrastructure.filter.TracingInterceptor;
import io.micrometer.tracing.Tracer;

@Configuration
public class TracingConfiguration implements WebMvcConfigurer {

    @NonNull
    private final TracingInterceptor tracingInterceptor;

    public TracingConfiguration(Tracer tracer) {
        this.tracingInterceptor = new TracingInterceptor(tracer);
    }

    @Override
    public void addInterceptors(
        @NonNull InterceptorRegistry registry) {
        registry.addInterceptor(tracingInterceptor);
    }
}
