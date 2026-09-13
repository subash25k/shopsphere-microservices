package com.shopsphere.apigateway.filter;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteValidator {

    public static final List<String> OPEN_API_ENDPOINTS = List.of(
            "/auth/register",
            "/auth/login",
            "/eureka",
            "/actuator",
            "/v3/api-docs",
            "/swagger-ui"
    );

    public Predicate<ServerHttpRequest> isSecured =
            request -> {
                String path = request.getURI().getPath();
                // Allow GET requests on /products and /categories without authentication for public browsing
                if (request.getMethod().name().equalsIgnoreCase("GET") &&
                        (path.startsWith("/products") || path.startsWith("/categories"))) {
                    return false;
                }
                return OPEN_API_ENDPOINTS.stream().noneMatch(path::startsWith);
            };
}
