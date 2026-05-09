package com.mindbridge.mindbridge.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;
import java.util.HashMap;

@Service
public class QLearningService {

    @Value("${flask.api.url:http://localhost:5000}")
    private String flaskApiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public String recommend(String profil, Integer state) {
        // Mock موقت — غادي نبدلوها مع Flask
        return switch (state) {
            case 0 -> "0"; // FACILE
            case 2 -> "2"; // DIFFICILE
            default -> "1"; // MOYEN
        };
    }

    public void updateQ(String profil, Integer state,
                        Integer action, Float reward, Integer nextState) {
        
        System.out.println("Q-update mock: profil=" + profil +
                           " state=" + state + " action=" + action +
                           " reward=" + reward);
    }

    @SuppressWarnings("unchecked")
    public String recommendFromFlask(String profil, Integer state) {
        try {
            String url = flaskApiUrl + "/recommend";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = new HashMap<>();
            body.put("profil", profil);
            body.put("state", state);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(
                    url, request, (Class<Map<String, Object>>) (Class<?>) Map.class);
            return response.getBody().get("action").toString();
        } catch (Exception e) {
            // Fallback si Flask maكدرش يرد
            return String.valueOf(state);
        }
    }

    public void updateQFromFlask(String profil, Integer state,
                                  Integer action, Float reward, Integer nextState) {
        try {
            String url = flaskApiUrl + "/update";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = new HashMap<>();
            body.put("profil", profil);
            body.put("state", state);
            body.put("action", action);
            body.put("reward", reward);
            body.put("next_state", nextState);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            restTemplate.postForEntity(url, request, Map.class);
        } catch (Exception e) {
            System.out.println("Flask unavailable: " + e.getMessage());
        }
    }
}
