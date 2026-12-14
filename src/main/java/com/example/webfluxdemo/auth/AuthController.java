package com.example.webfluxdemo.auth;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	public static final String TOKEN_HEADER = "X-Realm-Token";

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/login")
	public Mono<LoginResponse> login(@RequestBody LoginRequest request) {
		return authService.login(request);
	}

	@GetMapping("/me")
	public Mono<LoginResponse> me(@RequestHeader(value = TOKEN_HEADER, required = false) String token) {
		return authService.me(token)
				.map(s -> new LoginResponse(s.token(), s.operator(), s.displayName(), s.role()));
	}

	@PostMapping("/logout")
	public Mono<Void> logout(@RequestHeader(value = TOKEN_HEADER, required = false) String token) {
		return authService.logout(token);
	}
}
