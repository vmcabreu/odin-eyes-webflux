package com.example.webfluxdemo.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Mono;

@Service
public class AuthService {

	private static final Duration TTL = Duration.ofHours(12);

	private static final Map<String, DemoUser> USERS = Map.of(
			"mira", new DemoUser("mira", "crystal", "liveops-mira", "Mira Fox", "Duty Lead"),
			"kael", new DemoUser("kael", "aether", "duty-kael", "Kael Drakes", "Raid Ops"),
			"nyssa", new DemoUser("nyssa", "lumen", "ops-nyssa", "Nyssa Vale", "Support"));

	private final ConcurrentHashMap<String, AuthSession> sessions = new ConcurrentHashMap<>();

	public Mono<LoginResponse> login(LoginRequest request) {
		return Mono.fromCallable(() -> {
			if (request == null || blank(request.username()) || blank(request.password())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario y contraseña requeridos");
			}

			String userKey = request.username().trim().toLowerCase(Locale.ROOT);
			DemoUser user = USERS.get(userKey);
			if (user == null || !user.password().equals(request.password())) {
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
			}

			purgeExpired();
			if (hasActiveSession(userKey, user.operator())) {
				throw new ResponseStatusException(
						HttpStatus.CONFLICT,
						"Este operador ya tiene una sesión activa. Cierra sesión antes de volver a entrar.");
			}

			String token = UUID.randomUUID().toString();
			AuthSession session = new AuthSession(
					token,
					userKey,
					user.operator(),
					user.displayName(),
					user.role(),
					Instant.now().plus(TTL));
			sessions.put(token, session);
			return new LoginResponse(token, session.operator(), session.displayName(), session.role());
		});
	}

	public Mono<AuthSession> me(String token) {
		return Mono.fromCallable(() -> requireSession(token));
	}

	public Mono<Void> logout(String token) {
		return Mono.fromRunnable(() -> {
			if (!blank(token)) {
				sessions.remove(token.trim());
			}
		});
	}

	public AuthSession requireSession(String token) {
		if (blank(token)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión requerida");
		}
		AuthSession session = sessions.get(token.trim());
		if (session == null || session.expired(Instant.now())) {
			if (session != null) {
				sessions.remove(token.trim());
			}
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida o expirada");
		}
		return session;
	}

	public boolean isValid(String token) {
		try {
			requireSession(token);
			return true;
		} catch (ResponseStatusException ex) {
			return false;
		}
	}

	private boolean hasActiveSession(String username, String operator) {
		Instant now = Instant.now();
		return sessions.values().stream().anyMatch(s ->
				!s.expired(now)
						&& (username.equalsIgnoreCase(s.username())
								|| operator.equalsIgnoreCase(s.operator())));
	}

	private void purgeExpired() {
		Instant now = Instant.now();
		sessions.entrySet().removeIf(e -> e.getValue().expired(now));
	}

	private static boolean blank(String value) {
		return value == null || value.isBlank();
	}

	private record DemoUser(
			String username,
			String password,
			String operator,
			String displayName,
			String role) {
	}
}
