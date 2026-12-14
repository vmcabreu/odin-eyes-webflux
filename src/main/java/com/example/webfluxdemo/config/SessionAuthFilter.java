package com.example.webfluxdemo.config;

import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.example.webfluxdemo.auth.AuthController;
import com.example.webfluxdemo.auth.AuthService;

import reactor.core.publisher.Mono;

@Component
@Order(-90)
public class SessionAuthFilter implements WebFilter {

	private final AuthService authService;

	public SessionAuthFilter(AuthService authService) {
		this.authService = authService;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS) {
			return chain.filter(exchange);
		}

		String path = exchange.getRequest().getURI().getPath();
		if (isPublic(path)) {
			return chain.filter(exchange);
		}

		if (!(path.startsWith("/api/") || path.startsWith("/ws/"))) {
			return chain.filter(exchange);
		}

		String token = exchange.getRequest().getHeaders().getFirst(AuthController.TOKEN_HEADER);
		if (token == null || token.isBlank()) {
			token = exchange.getRequest().getQueryParams().getFirst("token");
		}

		if (authService.isValid(token)) {
			return chain.filter(exchange);
		}

		exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
		return exchange.getResponse().setComplete();
	}

	private static boolean isPublic(String path) {
		return "/api/auth/login".equals(path)
				|| path.startsWith("/api/webhooks/")
				|| path.startsWith("/downstream/");
	}
}
