package com.madda.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r.path("/api/v1/users/**")
                        .uri("lb://user-service"))
                .route("admin-service", r -> r.path("/api/v1/admin/**")
                        .uri("lb://admin-service"))
                .route("rfq-service", r -> r.path("/api/v1/rfqs/**")
                        .uri("lb://rfq-service"))
                .route("quotation-service", r -> r.path("/api/v1/quotations/**")
                        .uri("lb://quotation-service"))
                .build();
    }
}
