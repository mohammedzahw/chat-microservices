package com.example.api_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.api_service.dto.LogEvent;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final TokenUtil tokenUtil;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public SecurityConfig(TokenUtil tokenUtil, KafkaTemplate<String, Object> kafkaTemplate) {
        this.tokenUtil = tokenUtil;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /*****************************************************************************************************/
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/auth/**",
                                "/public/users/**",
                                "/public/conversations/**",
                                "/ws/**")
                        .permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(authFilter(), UsernamePasswordAuthenticationFilter.class);
        kafkaTemplate.send("logs", new LogEvent().info("api-service", "Security config built"));
        return http.build();
    }

    /*****************************************************************************************************/

    @Bean
    public AuthFilter authFilter() {
        return new AuthFilter(tokenUtil, kafkaTemplate);
    }

}