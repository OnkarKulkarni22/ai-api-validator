package com.project.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.util.Map;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AISuggestionService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public String analyzeValidation(String validationResult) {
        if ("Valid".equals(validationResult)) {
            return "AI Analysis: The user data is valid and follows best practices.";
        }

        if (apiKey == null || apiKey.equals("YOUR_API_KEY_HERE")) {
            log.warn("Gemini API Key is missing or default. Skipping AI call.");
            return "AI Analysis: [API Key missing] Please provide a valid Gemini API key in application.properties for real-time analysis.";
        }

        try {
            log.info("Requesting AI suggestion for validation result: {}", validationResult);
            String prompt = "The following API validation error occurred: '" + validationResult + "'. Provide a short, user-friendly suggestion on how to fix this for a registration form.";
            
            Map<String, Object> part = Map.of("text", prompt);
            Map<String, Object> content = Map.of("parts", List.of(part));
            Map<String, Object> body = Map.of("contents", List.of(content));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            String urlWithKey = apiUrl + "?key=" + apiKey;

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(urlWithKey, request, Map.class);
            
            // Basic extraction of response text from Gemini structure
            if (response != null && response.containsKey("candidates")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
                if (!candidates.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> firstCandidate = candidates.get(0);
                    @SuppressWarnings("unchecked")
                    Map<String, Object> contentMap = (Map<String, Object>) firstCandidate.get("content");
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> parts = (List<Map<String, Object>>) contentMap.get("parts");
                    return "AI Suggestion: " + parts.get(0).get("text");
                }
            }
            return "AI Analysis: Unable to parse AI response, but validation failed.";
        } catch (Exception e) {
            return "AI Analysis: Error calling AI service: " + e.getMessage();
        }
    }
}
