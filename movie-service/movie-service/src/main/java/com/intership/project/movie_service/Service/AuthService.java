package com.intership.project.movie_service.Service;

import com.intership.project.movie_service.DTO.Reponse.IntrospectResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuthService {
    @Autowired
    RestTemplate restTemplate;
    public static final String AUTH_SERVICE = "http://authentication-service";

    public IntrospectResponse introspect() {
        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                        .getRequest();
        String token = request.getHeader("Authorization");
        // Gắn token vào header mới để gọi sang Auth Service
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<IntrospectResponse> response = restTemplate.exchange(
                AUTH_SERVICE + "/auth/introspect",
                HttpMethod.GET,
                entity,
                IntrospectResponse.class
        );
        return response.getBody();
    }
}
