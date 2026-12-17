package com.ailayout.api_gateway;

import java.net.URI;

import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class GatewayConfig {

    @Bean
    public RouterFunction<ServerResponse> authServiceRoute() {
        return GatewayRouterFunctions.route("auth-service")
                .route(RequestPredicates.path("/api/v1/auth/**"),
                        HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(URI.create("http://localhost:8081")))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> coreServiceRoute() {
        return GatewayRouterFunctions.route("core-service")
                .route(RequestPredicates.path("/api/v1/projects/**")
                        .or(RequestPredicates.path("/api/v1/projects")),
                        HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(URI.create("http://localhost:8080")))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> assetServiceRoute() {
        return GatewayRouterFunctions.route("asset-service")
                .route(RequestPredicates.path("/api/v1/assets/**")
                        .or(RequestPredicates.path("/api/v1/assets")),
                        HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(URI.create("http://localhost:8082")))
                .build();
    }
}
