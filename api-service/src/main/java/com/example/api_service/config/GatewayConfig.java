package com.example.api_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;
import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;

@Configuration
public class GatewayConfig {

        @SuppressWarnings("null")
        @Bean
        public RouterFunction<ServerResponse> gatewayRouterFunctions() {
                return route("user-service")
                                .route(path("/api/v1/users/**", "/api/v1/auth/**", "/public/users/**"), http())
                                .filter(lb("user-service"))
                                .build()

                                .and(route("chat-service")
                                                .route(path("/api/v1/conversations/**", "/api/v1/groups/**",
                                                                "/api/v1/private-chats/**",
                                                                "/public/conversations/**"),
                                                                http())
                                                .filter(lb("chat-service"))
                                                .build());
        }
}