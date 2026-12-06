package com.threadform.gateway;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

@Configuration
@EnableWebSecurity
public class GatewaySecurityConfiguration {

	@Bean
	SecretKey jwtSecretKey(@Value("${threadform.security.jwt-secret}") String encodedSecret) {
		byte[] secret = Base64.getDecoder().decode(encodedSecret);
		if (secret.length < 32) {
			throw new IllegalArgumentException("JWT_SECRET must decode to at least 32 bytes.");
		}
		return new SecretKeySpec(secret, "HmacSHA256");
	}

	@Bean
	JwtDecoder jwtDecoder(SecretKey secretKey) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
				.macAlgorithm(MacAlgorithm.HS256)
				.build();
		decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("threadform-auth"));
		return decoder;
	}

	@Bean
	SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			AuthorizationManager<RequestAuthorizationContext> guestOwner,
			AuthorizationManager<RequestAuthorizationContext> accountOwner) throws Exception {
		http
				.csrf(AbstractHttpConfigurer::disable)
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers("/actuator/health").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
						.requestMatchers("/api/auth/me").authenticated()
						.requestMatchers("/api/catalog/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/inventory/*").permitAll()
						.requestMatchers("/api/account/cart/**").access(accountOwner)
						.requestMatchers("/api/account/orders/**").access(accountOwner)
						.requestMatchers(HttpMethod.GET, "/api/account/notifications/*").access(accountOwner)
						.requestMatchers(HttpMethod.PUT, "/api/account/notifications/*/*/read").access(accountOwner)
						.requestMatchers("/api/cart/*/merge").denyAll()
						.requestMatchers("/api/cart/**").access(guestOwner)
						.requestMatchers("/api/orders/**").access(guestOwner)
						.requestMatchers(HttpMethod.GET, "/api/notifications/*").access(guestOwner)
						.requestMatchers(HttpMethod.PUT, "/api/notifications/*/*/read").access(guestOwner)
						.anyRequest().denyAll())
				.oauth2ResourceServer(resourceServer -> resourceServer.jwt(Customizer.withDefaults()));
		return http.build();
	}

	@Bean
	AuthorizationManager<RequestAuthorizationContext> guestOwner() {
		return ownershipManager(true, false);
	}

	@Bean
	AuthorizationManager<RequestAuthorizationContext> accountOwner() {
		return ownershipManager(false, true);
	}

	private AuthorizationManager<RequestAuthorizationContext> ownershipManager(boolean allowGuest, boolean accountPath) {
		return (authentication, context) -> {
			Authentication current = authentication.get();
			if (current instanceof JwtAuthenticationToken jwtAuthentication) {
				String requestedOwner = ownerFromPath(context.getRequest(), accountPath);
				return new AuthorizationDecision(
						requestedOwner != null && requestedOwner.equals(jwtAuthentication.getName()));
			}
			return new AuthorizationDecision(allowGuest && current instanceof AnonymousAuthenticationToken);
		};
	}

	private String ownerFromPath(HttpServletRequest request, boolean accountPath) {
		String[] segments = request.getRequestURI().split("/");
		int ownerIndex = accountPath ? 4 : 3;
		return segments.length > ownerIndex ? segments[ownerIndex] : null;
	}
}
