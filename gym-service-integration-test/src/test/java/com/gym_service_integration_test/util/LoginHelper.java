package com.gym_service_integration_test.util;

import com.gym.gym_service.auth.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class LoginHelper {

    @Autowired
    private ResponseContext responseContext;

    @Autowired
    private TestRestTemplate testRestTemplate;

    public ResponseEntity<String> login() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AuthContext> request = new HttpEntity<>(responseContext.getAuthContext(), headers);

        ResponseEntity<String> loginResponse =
                testRestTemplate.postForEntity("/gym/users/login", request, String.class);

        String authHeader = loginResponse.getHeaders().getFirst("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring("Bearer ".length());
            responseContext.setToken(token);
        }

        return loginResponse;
    }
}
