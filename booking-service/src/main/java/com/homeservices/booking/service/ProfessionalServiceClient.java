package com.homeservices.booking.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Service
public class ProfessionalServiceClient {

    private final RestTemplate restTemplate = new RestTemplate();
    
    private final String BASE_URL = "http://localhost:8081/professionals/offers/";

    public void updateOfferStatus(Integer offerId, String status) {
        try {
            String url = BASE_URL + offerId + "/status";
            Map<String, String> body = new HashMap<>();
            body.put("status", status);

            restTemplate.postForEntity(url, body,Void.class);
            //System.out.println("Sync success: Offer " + offerId + " set to " + status);
        } catch (Exception e) {
            //System.err.println("External Sync Failed for Offer " + offerId + ": " + e.getMessage());
        }
    }
}