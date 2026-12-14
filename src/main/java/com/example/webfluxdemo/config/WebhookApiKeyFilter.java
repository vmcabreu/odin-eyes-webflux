package com.example.webfluxdemo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

@Component
@Order(-100)
public class WebhookApiKeyFilter implements WebFilter {

	private final String apiKey;

	public WebhookApiKeyFilter(@Value("${app.webhook.api-key}") String apiKey) {
		this.apiKey = apiKey;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		String path = exchange.getRequest().getURI().getPath();
		if (!path.startsWith("/api/webhooks/")) {
			return chain.filter(exchange);
		}

		String provided = exchange.getRequest().getHeaders().getFirst("X-Api-Key");
		if (apiKey.equals(provided)) {
			return chain.filter(exchange);
		}

		exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
		return exchange.getResponse().setComplete();
	}
}
