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
            "/swagger-ui",
            "/notifications",
            "/favicon.ico",
            "/index.html"
    );

    public Predicate<ServerHttpRequest> isSecured =
            request -> {
                String path = request.getURI().getPath();
                if (path.equals("/") || path.endsWith(".html") || path.endsWith(".css") || path.endsWith(".js") || path.endsWith(".ico") || path.endsWith(".png")) {
                    return false;
                }
                // Allow GET requests on /products, /categories, and /notifications without authentication
                if (request.getMethod().name().equalsIgnoreCase("GET") &&
                        (path.startsWith("/products") || path.startsWith("/categories") || path.startsWith("/notifications"))) {
                    return false;
                }
                return OPEN_API_ENDPOINTS.stream().noneMatch(path::startsWith);
            };
}
