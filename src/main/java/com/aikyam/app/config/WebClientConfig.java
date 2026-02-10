package com.aikyam.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
	
	@Value("${matrix.base.url}")
	private String matrixBaseUrl;
	
	@Bean
	public WebClient matrixWebClient() {
		return WebClient.builder()
				.baseUrl(matrixBaseUrl)
				.build();
	}
}
