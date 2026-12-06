package com.threadform.gateway;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

class GatewaySecurityConfigurationTests {

	private static final String ACCOUNT_ID = "f7fa46b7-e4d6-4e8d-a5a2-63e47d741a25";

	private final GatewaySecurityConfiguration configuration = new GatewaySecurityConfiguration();

	@Test
	void guestRoutesRemainAvailableToAnonymousUsers() {
		assertTrue(configuration.guestOwner().authorize(
				() -> anonymousAuthentication(),
				context("/api/cart/" + ACCOUNT_ID)).isGranted());
	}

	@Test
	void accountRoutesRejectAnonymousUsers() {
		assertFalse(configuration.accountOwner().authorize(
				() -> anonymousAuthentication(),
				context("/api/account/cart/" + ACCOUNT_ID)).isGranted());
	}

	@Test
	void accountRoutesRequireTheMatchingTokenSubject() {
		assertTrue(configuration.accountOwner().authorize(
				() -> jwtAuthentication(ACCOUNT_ID),
				context("/api/account/orders/" + ACCOUNT_ID)).isGranted());
		assertTrue(configuration.accountOwner().authorize(
				() -> jwtAuthentication(ACCOUNT_ID),
				context("/api/account/orders/" + ACCOUNT_ID + "/order-id/payment")).isGranted());
		assertFalse(configuration.accountOwner().authorize(
				() -> jwtAuthentication("2f7e4c64-13e7-4a2e-96db-62d81a287f90"),
				context("/api/account/orders/" + ACCOUNT_ID)).isGranted());
	}

	@Test
	void nestedGuestPaymentRoutesRemainBoundToTheGuestOwner() {
		assertTrue(configuration.guestOwner().authorize(
				() -> anonymousAuthentication(),
				context("/api/orders/" + ACCOUNT_ID + "/order-id/payment")).isGranted());
		assertFalse(configuration.guestOwner().authorize(
				() -> jwtAuthentication("2f7e4c64-13e7-4a2e-96db-62d81a287f90"),
				context("/api/orders/" + ACCOUNT_ID + "/order-id/payment")).isGranted());
	}

	@Test
	void aTokenOwnerCanStillUseTheirSeparateGuestRoute() {
		assertTrue(configuration.guestOwner().authorize(
				() -> jwtAuthentication(ACCOUNT_ID),
				context("/api/cart/" + ACCOUNT_ID)).isGranted());
	}

	private RequestAuthorizationContext context(String path) {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRequestURI(path);
		return new RequestAuthorizationContext(request);
	}

	private AnonymousAuthenticationToken anonymousAuthentication() {
		return new AnonymousAuthenticationToken(
				"test-key",
				"anonymousUser",
				List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
	}

	private JwtAuthenticationToken jwtAuthentication(String subject) {
		Jwt jwt = Jwt.withTokenValue("test-token")
				.header("alg", "HS256")
				.subject(subject)
				.claim("iss", "threadform-auth")
				.build();
		return new JwtAuthenticationToken(jwt);
	}
}
