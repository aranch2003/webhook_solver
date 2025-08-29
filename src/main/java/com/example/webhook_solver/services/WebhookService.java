package com.example.webhook_solver.service;

import com.example.webhook_solver.dto.QuerySubmissionRequest;
import com.example.webhook_solver.dto.WebhookRequest;
import com.example.webhook_solver.dto.WebhookResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);

    private static final String WEBHOOK_GENERATE_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String FALLBACK_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

    private static final String SQL_QUERY = """
            SELECT 
              p.amount AS salary,
              CONCAT(e.first_name, ' ', e.last_name) AS name,
              TIMESTAMPDIFF(YEAR, e.dob, CURDATE()) AS age,
              d.department_name
            FROM payments p
            JOIN employee e ON e.emp_id = p.emp_id
            JOIN department d ON d.department_id = e.department
            WHERE DAY(p.payment_time) <> 1
            ORDER BY p.amount DESC
            LIMIT 1;""";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WebhookService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public void processWebhookFlow() {
        try {
            // Step 1: Generate webhook
            logger.info("Step 1: Sending POST request to generate webhook...");
            WebhookResponse webhookResponse = generateWebhook();

            // Step 2: Submit query
            logger.info("Step 2: Submitting SQL query to webhook...");
            submitQuery(webhookResponse);

            logger.info("Webhook flow completed successfully!");

        } catch (Exception e) {
            logger.error("Error in webhook flow: ", e);
            throw new RuntimeException("Webhook flow failed", e);
        }
    }

    private WebhookResponse generateWebhook() {
        try {
            WebhookRequest request = new WebhookRequest();
            request.setName("John Doe");
            request.setRegNo("REG12347");
            request.setEmail("john@example.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);

            logger.info("Sending request to: {}", WEBHOOK_GENERATE_URL);
            logger.info("Request body: {}", objectMapper.writeValueAsString(request));

            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                    WEBHOOK_GENERATE_URL,
                    entity,
                    WebhookResponse.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                WebhookResponse webhookResponse = response.getBody();
                logger.info("Webhook generated successfully!");
                logger.info("Webhook URL: {}", webhookResponse.getWebhook());
                logger.info("Access Token: {}", webhookResponse.getAccessToken());
                return webhookResponse;
            } else {
                throw new RuntimeException("Failed to generate webhook. Status: " + response.getStatusCode());
            }

        } catch (Exception e) {
            logger.error("Error generating webhook: ", e);
            throw new RuntimeException("Failed to generate webhook", e);
        }
    }

    private void submitQuery(WebhookResponse webhookResponse) {
        try {
            String webhookUrl = webhookResponse.getWebhook();
            String accessToken = webhookResponse.getAccessToken();

            // Use fallback URL if webhook URL is null or empty
            if (webhookUrl == null || webhookUrl.trim().isEmpty()) {
                logger.warn("Webhook URL is empty, using fallback URL");
                webhookUrl = FALLBACK_WEBHOOK_URL;
            }

            QuerySubmissionRequest queryRequest = new QuerySubmissionRequest();
            queryRequest.setFinalQuery(SQL_QUERY);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Add Authorization header (no "Bearer" prefix as specified)
            if (accessToken != null && !accessToken.trim().isEmpty()) {
                headers.set("Authorization", accessToken);
            }

            HttpEntity<QuerySubmissionRequest> entity = new HttpEntity<>(queryRequest, headers);

            logger.info("Submitting query to: {}", webhookUrl);
            logger.info("Query: {}", SQL_QUERY);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    webhookUrl,
                    entity,
                    String.class
            );

            logger.info("Query submission response status: {}", response.getStatusCode());
            logger.info("Query submission response body: {}", response.getBody());

            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Query submitted successfully!");
            } else {
                logger.warn("Query submission returned non-success status: {}", response.getStatusCode());
            }

        } catch (Exception e) {
            logger.error("Error submitting query: ", e);
            throw new RuntimeException("Failed to submit query", e);
        }
    }
}