package com.gateway.gateway.fallBackController.filter;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteValidator {

    public static final List<String> openApiEndpoints = List.of(
            "/user/registerNewUser",
            "/kyria/newBase",
            "/kyria/license/type/all",
            "/user/authenticate",
            "/kyria/person/create",
            "/eureka"
    );
//
    public Predicate<ServerHttpRequest> isSecured =
            request -> openApiEndpoints
                    .stream()
                    .noneMatch(uri -> request.getURI().getPath().contains(uri));

}

