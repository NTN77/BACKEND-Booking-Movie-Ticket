package com.intership.project.api_GateWay.Configuration;

import com.intership.project.api_GateWay.DTO.Request.IntrospectRequest;
import com.intership.project.api_GateWay.DTO.Response.IntrospectResponse;
import com.intership.project.api_GateWay.Filter.RouterValidator;
import com.intership.project.api_GateWay.Util.VerifyToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsConfiguration;

import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.server.ResponseStatusException;

@Component
public class SecurityConfig extends AbstractGatewayFilterFactory<SecurityConfig.Config> {
    @Autowired
    private RouterValidator validator;

    @Autowired
    private VerifyToken jwtUtil;

    public SecurityConfig() {super(Config.class);}

    @Override
    public GatewayFilter apply(Config config) {
        return ((exchange, chain) -> {
            if(validator.isSecurity.test(exchange.getRequest())) {
                //check header contains token or no
                if(!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Token not found!");
                }
                //select token from header
                String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
                if(authHeader != null && authHeader.startsWith("Bearer ")) {
                    String finalAuthHeader = authHeader;
                    //Dùng để đẩy nó lên Header cho các service khác lấy token
                    exchange = exchange.mutate()
                            .request(r -> r.headers(headers -> headers.set(HttpHeaders.AUTHORIZATION, finalAuthHeader)))
                            .build();
                    authHeader = authHeader.substring(7);
                }
                try {
                //validate
                IntrospectResponse valid = jwtUtil.introspect(IntrospectRequest.builder().token(authHeader).build());
                if(!valid.isValid()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Token not found!");

                } catch (Exception e) {
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Token not found!");

                }
            }
            return chain.filter(exchange);
        });
    }
    public static class Config {}

    @Bean
    public CorsWebFilter corsWebFilter(){
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.addAllowedOrigin("http://localhost:3000");
        corsConfig.addAllowedMethod("*");
        corsConfig.addAllowedHeader("*");
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**",corsConfig);
        return new CorsWebFilter(source);
    }
}

