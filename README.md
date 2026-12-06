# API gateway

Spring Cloud Gateway Server Web MVC entry point for the Thread & Form APIs.
It routes requests by path to the catalog and domain services.

## Local development

Prerequisites: Java 21 and the downstream service that you want to call.

```powershell
.\mvnw.cmd spring-boot:run
```

The gateway listens on port `8081`; its health endpoint is
`http://localhost:8081/actuator/health`.

| Path | Local destination |
| --- | --- |
| `/api/catalog/**` | `http://localhost:8080` |
| `/api/auth/**` | `http://localhost:8082` |
| `/api/cart/**` | `http://localhost:8083` |
| `/api/account/cart/**` | `http://localhost:8083` |
| `/api/orders/**` | `http://localhost:8084` |
| `/api/account/orders/**` | `http://localhost:8084` |
| `/api/inventory/**` | `http://localhost:8085` |
| `/api/payments/**` | `http://localhost:8086` |
| `/api/notifications/**` | `http://localhost:8087` |
| `/api/account/notifications/**` | `http://localhost:8087` |

Set the corresponding `*_SERVICE_URL` environment variable to override a
destination. Route definitions are in `GatewayRoutes.java`.

The Gateway validates HS256 JWTs issued by Auth. Set the same Base64-encoded
`JWT_SECRET` used by the Auth service. Catalog and guest shopping routes remain
available without an account; if a token is supplied, guest paths must match
its subject. Account cart, order, and notification routes require a token whose
subject matches the account ID in the path. Guest-cart merge is available only
under the authenticated `/api/account/cart/{accountId}/merge` route. Customers
submit mock payment details through the owner-checked order payment routes; raw
`/api/payments/**`, inventory reservation, and notification creation routes
are not exposed through the Gateway.

The Compose stack publishes service ports for local development. Direct calls
to those ports bypass Gateway authorization; keep service ports private in a
deployment. Rate limiting and production service discovery are not configured.

## Checks

```powershell
.\mvnw.cmd test
```
