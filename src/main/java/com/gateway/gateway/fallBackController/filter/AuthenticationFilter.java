package com.gateway.gateway.fallBackController.filter;

import com.gateway.gateway.fallBackController.Util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

//extends AbstractGatewayFilterFactory<AuthenticationFilter.Config>
@RefreshScope
@Component
public class AuthenticationFilter implements GatewayFilter {

    @Autowired
    private RouteValidator validator;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (validator.isSecured.test(request)) {
            if (isAuthMissing(request))
                return onError(exchange, "Authorization header is missing in request", HttpStatus.UNAUTHORIZED);

            final String token = getAuthHeader(request);

            if (token == null || token.trim().isEmpty() || !token.startsWith("Bearer ")) {
                return onError(exchange, "Invalid token format", HttpStatus.FORBIDDEN);
            }

            // Extraire le jeton sans l'espacement supplémentaire
            String jwtToken = token.substring(7).trim();

            if (!jwtUtil.isTokenValid(jwtToken)) {
                return onError(exchange, "Token is not valid", HttpStatus.FORBIDDEN);
            }

            // Mettre à jour la demande avec le jeton JWT correctement formaté
            updateRequest(exchange, jwtToken);
        }

        return chain.filter(exchange);
    }


    private Mono<Void> onError(ServerWebExchange exchange, String error, HttpStatus httpStatus){
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        return  response.setComplete();
    }

    private String getAuthHeader(ServerHttpRequest request){
        return request.getHeaders().getOrEmpty("Authorization").get(0);
    }

    private void updateRequest(ServerWebExchange exchange , String token){
        Claims claims = jwtUtil.getAllClaimsFromToken(token);
        exchange.getRequest().mutate()
                .header("email",String.valueOf(claims.get("email")))
                .build();
    }

    private  boolean isAuthMissing (ServerHttpRequest serverHttpRequest){
        return !serverHttpRequest.getHeaders().containsKey("Authorization");
    }



//    public AuthenticationFilter() {
//        super(Config.class);
//    }

//    @Override
//    public GatewayFilter apply(Config config) {
//        return ((exchange, chain) -> {
//            if (validator.isSecured.test(exchange.getRequest())) {
//                //header contains token or not
//                if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
//                    throw new ApiRequestException("missing authorization header");
//                }
//
//                String authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
//                if (authHeader != null && authHeader.startsWith("Bearer ")) {
//                    authHeader = authHeader.substring(7);
//                }
//                try {
////                    //REST call to AUTH service
////                    template.getForObject("http://KYRIA-CORE-MANAGEMENT//user//validate-token?token" + authHeader, String.class);
//                    jwtUtil.validateToken(authHeader);
//
//                } catch (Exception e) {
//                    System.out.println("invalid access...!");
//                    throw new RuntimeException("un authorized access to application");
//                }
//            }
//            return chain.filter(exchange);
//        });
//    }
//
//    public static class Config{}


}
