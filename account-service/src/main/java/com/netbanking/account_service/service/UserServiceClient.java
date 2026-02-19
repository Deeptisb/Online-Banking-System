package com.netbanking.account_service.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class UserServiceClient {

    private final RestTemplate restTemplate = new RestTemplate();

    public String getEmailByUserId(Long userId) {
        String url = "http://localhost:8081/api/users/" + userId + "/email"; // adjust port/path
        return restTemplate.getForObject(url, String.class);
    }
}

