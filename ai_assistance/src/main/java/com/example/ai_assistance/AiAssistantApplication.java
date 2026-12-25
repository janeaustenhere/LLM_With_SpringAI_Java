package com.example.ai_assistance;

import org.springframework.boot.SpringApplication;
import com.example.ai_assistance.config.AssistantProperties;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AssistantProperties.class)
public class AiAssistantApplication {

	public static void main(String[] args) {
		System.setProperty("java.net.preferIPv4Stack", "true");
		SpringApplication.run(
				AiAssistantApplication.class,
				args
		);
	}
}