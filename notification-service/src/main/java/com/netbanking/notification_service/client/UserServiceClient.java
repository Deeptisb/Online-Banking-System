package com.netbanking.notification_service.client;


import com.netbanking.notification_service.dto.UserDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class UserServiceClient {

    private final RestTemplate restTemplate = new RestTemplate();

    public String getUserEmail(Long userId) {
        String url = "http://localhost:8081/api/users/" + userId;
        UserDTO user = restTemplate.getForObject(url, UserDTO.class);
        return user != null ? user.getEmail() : null;
    }
}

