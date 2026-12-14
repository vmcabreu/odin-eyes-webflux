package com.example.webfluxdemo.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.reactive.HandlerMapping;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
import org.springframework.web.reactive.socket.server.support.WebSocketHandlerAdapter;

import com.example.webfluxdemo.alert.AlertWebSocketHandler;

@Configuration
public class WebSocketConfig {

	@Bean
	HandlerMapping alertWebSocketMapping(AlertWebSocketHandler alertWebSocketHandler) {
		SimpleUrlHandlerMapping mapping = new SimpleUrlHandlerMapping();
		mapping.setOrder(-1);
		mapping.setUrlMap(Map.of("/ws/alerts", alertWebSocketHandler));

		CorsConfiguration cors = new CorsConfiguration();
		cors.addAllowedOrigin("http://localhost:5173");
		cors.addAllowedOrigin("http://127.0.0.1:5173");
		cors.addAllowedHeader("*");
		cors.addAllowedMethod("*");
		mapping.setCorsConfigurations(Map.of("/ws/alerts", cors));

		return mapping;
	}

	@Bean
	WebSocketHandlerAdapter webSocketHandlerAdapter() {
		return new WebSocketHandlerAdapter();
	}
}
