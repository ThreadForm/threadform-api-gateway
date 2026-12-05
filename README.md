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
| `/api/orders/**` | `http://localhost:8084` |
| `/api/inventory/**` | `http://localhost:8085` |
| `/api/payments/**` | `http://localhost:8086` |
| `/api/notifications/**` | `http://localhost:8087` |

Set the corresponding `*_SERVICE_URL` environment variable to override a
destination. Route definitions are in `GatewayRoutes.java`.

This starter currently handles routing only. Authentication, authorization,
rate limiting, and production service discovery are not configured yet.

## Checks

```powershell
.\mvnw.cmd test
```
