package com.netbanking.notification_service.client;


import com.netbanking.notification_service.dto.AccountDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AccountServiceClient {

    private final RestTemplate restTemplate = new RestTemplate();

    public Long getUserIdByAccountNo(Long accountNo) {
        String url = "http://localhost:8082/api/accounts/" + accountNo;
        AccountDTO account = restTemplate.getForObject(url, AccountDTO.class);
        return account != null ? account.getUserId() : null;
    }
}

