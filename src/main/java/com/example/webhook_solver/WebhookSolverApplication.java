package com.example.webhook_solver;

import com.example.webhook_solver.service.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WebhookSolverApplication implements CommandLineRunner {

	private static final Logger logger = LoggerFactory.getLogger(WebhookSolverApplication.class);

	@Autowired
	private WebhookService webhookService;

	public static void main(String[] args) {
		SpringApplication.run(WebhookSolverApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		logger.info("Starting Webhook Solver Application...");
		try {
			webhookService.processWebhookFlow();
			logger.info("Webhook flow completed successfully!");
		} catch (Exception e) {
			logger.error("Error processing webhook flow: ", e);
		}
	}
}