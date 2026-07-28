package com.homeservices.booking.service;

import com.homeservices.booking.UserInfo;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

@Component
public class UserServiceClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String USER_SERVICE_URL = "http://localhost:8084/api/users/information";

    public UserInfo getUserInfo(Integer userId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-User-Id", String.valueOf(userId));
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<UserInfo> response = restTemplate.exchange(
                USER_SERVICE_URL,
                HttpMethod.GET,
                entity,
                UserInfo.class
            );
            return response.getBody();
        } catch (Exception e) {
            return null;
        }
    }
}