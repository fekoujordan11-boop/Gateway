package com.gateway.gateway.fallBackController.Config;

import com.gateway.gateway.fallBackController.filter.AuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.cloud.netflix.hystrix.EnableHystrix;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableHystrix
@RequiredArgsConstructor

public class GatewayConfig {

    private final AuthenticationFilter filter;

    @Bean
    public RouteLocator routes (RouteLocatorBuilder builder){
        return builder.routes()
                .route("kyria-users", r -> r.path("/user/**","/role/**")
                        .filters(f -> f.filter(filter))
                        .uri("lb://KYRIA-USER-MANAGEMENT"))

                .route("kyria-core", r -> r.path("/kyria/**")
                        .filters(f -> f.filter(filter))
                        .uri("lb://KYRIA-CORE-MANAGEMENT"))
                .build();
    }
}
