package ru.altgtu.spisok.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TelegramGatewayService {

    @Value("${telegram.gateway.token}")
    private String token;

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String BASE_URL = "https://gatewayapi.telegram.org";

    /**
     * Отправка кода подтверждения на номер.
     * Возвращает request_id для последующей проверки кода.
     */
    public String sendVerificationCode(String phoneNumber, String code, int ttlSeconds) {
        String url = BASE_URL + "/sendVerificationMessage";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        // Тело запроса — requestBody
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("phone_number", phoneNumber);
        requestBody.put("code", code);
        requestBody.put("ttl", ttlSeconds);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            // Тело ответа — responseBody
            Map<String, Object> responseBody = response.getBody();

            if (responseBody != null && Boolean.TRUE.equals(responseBody.get("ok"))) {
                Map<String, Object> result = (Map<String, Object>) responseBody.get("result");
                return (String) result.get("request_id");
            } else {
                String errorCode = responseBody != null ? String.valueOf(responseBody.get("error")) : "unknown";
                System.err.println("Telegram Gateway вернул ошибку: " + errorCode);
                throw new RuntimeException("Ошибка Telegram Gateway: " + errorCode);
            }
        } catch (Exception e) {
            System.err.println("Ошибка отправки через Telegram Gateway: " + e.getMessage());
            throw new RuntimeException("Не удалось отправить код в Telegram", e);
        }
    }

    /**
     * Проверка кода, введённого пользователем.
     * Возвращает true, если код верный.
     */
    public boolean checkVerificationCode(String requestId, String code) {
        String url = BASE_URL + "/checkVerificationStatus";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        // Тело запроса — переименовали в requestBody
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("request_id", requestId);
        requestBody.put("code", code);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            // Тело ответа — переименовали в responseBody
            Map<String, Object> responseBody = response.getBody();

            if (responseBody != null && Boolean.TRUE.equals(responseBody.get("ok"))) {
                Map<String, Object> result = (Map<String, Object>) responseBody.get("result");
                Map<String, Object> verificationStatus = (Map<String, Object>) result.get("verification_status");
                String status = (String) verificationStatus.get("status");
                return "code_valid".equals(status);
            } else {
                String errorCode = responseBody != null ? (String) responseBody.get("error") : "unknown";
                System.err.println("Telegram Gateway вернул ошибку при проверке кода: " + errorCode);
                return false;
            }
        } catch (Exception e) {
            System.err.println("Ошибка проверки кода: " + e.getMessage());
            return false;
        }
    }
}