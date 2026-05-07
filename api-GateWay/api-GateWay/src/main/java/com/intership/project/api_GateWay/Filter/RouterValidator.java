package com.intership.project.api_GateWay.Filter;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouterValidator {
    public static final List<String> openApiEndPoint = List.of(
            "/auth/login",
            "/auth/createUser",
            "/eureka",
            "/ws"
    );
    public Predicate<ServerHttpRequest> isSecurity =
            serverHttpRequest -> openApiEndPoint
                    .stream()
                    .noneMatch(uri -> serverHttpRequest.getURI().getPath().startsWith(uri));
}
