package com.example.subscription.config;

import com.example.subscription.interceptor.ClientIdentifierInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebConfig configures custom MVC behaviors, including CORS mapping
 * and interceptor registrations.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Inject the ClientIdentifierInterceptor instance managed by Spring
    @Autowired
    private ClientIdentifierInterceptor clientIdentifierInterceptor;

    /**
     * Configure Cross-Origin Resource Sharing (CORS) rules.
     * Required so the React UI on port 5173 can send requests and share cookies with the backend.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // When allowCredentials is true, we must specify the exact origin rather than using "*"
                .allowedOrigins("http://localhost:5173")
                // Allow all common HTTP verbs used by the subscription controller
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                // Accept any custom request header passed by the client
                .allowedHeaders("*")
                // Allow standard cookie transmission in AJAX/Fetch cross-origin requests
                .allowCredentials(true)
                // Cache CORS preflight responses for 1 hour to reduce request overhead
                .maxAge(3600);
    }

    /**
     * Register MVC interceptors.
     * Enforces the execution of ClientIdentifierInterceptor on every REST API request.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(clientIdentifierInterceptor);
    }
}
