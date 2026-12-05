package com.threadform.gateway;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class GatewayRoutes {

	@Bean
	RouterFunction<ServerResponse> serviceRoutes(
			@Value("${threadform.routes.catalog.url}") String catalogUrl,
			@Value("${threadform.routes.auth.url}") String authUrl,
			@Value("${threadform.routes.cart.url}") String cartUrl,
			@Value("${threadform.routes.orders.url}") String ordersUrl,
			@Value("${threadform.routes.inventory.url}") String inventoryUrl,
			@Value("${threadform.routes.payments.url}") String paymentsUrl,
			@Value("${threadform.routes.notifications.url}") String notificationsUrl) {
		return proxy("catalog", "/api/catalog/**", catalogUrl)
				.and(proxy("auth", "/api/auth/**", authUrl))
				.and(proxy("cart", "/api/cart/**", cartUrl))
				.and(proxy("account-cart", "/api/account/cart/**", cartUrl))
				.and(proxy("orders", "/api/orders/**", ordersUrl))
				.and(proxy("account-orders", "/api/account/orders/**", ordersUrl))
				.and(proxy("inventory", "/api/inventory/**", inventoryUrl))
				.and(proxy("payments", "/api/payments/**", paymentsUrl))
				.and(proxy("notifications", "/api/notifications/**", notificationsUrl))
				.and(proxy("account-notifications", "/api/account/notifications/**", notificationsUrl));
	}

	private RouterFunction<ServerResponse> proxy(String routeId, String pathPattern, String destination) {
		return route(routeId)
				.route(path(pathPattern), http())
				.before(uri(destination))
				.build();
	}
}
