# ProductService

Spring Boot product catalogue service. Reads are public and cached in Redis; writes require an
`ADMIN` role in a JWT issued by [AuthService](https://github.com/phoenixKalpan/AuthService).

## Design

- **Two product sources behind one interface.** `product.source=db` (default) serves products from the
  service's own MySQL catalogue; `product.source=fakestore` serves them from the external
  [Fake Store API](https://fakestoreapi.com). The controller only knows `ProductService`.
- **Cache-aside with Redis** for single-product lookups (`GET /products/{id}`):
  `@Cacheable` on reads, `@CachePut` on update, `@CacheEvict` on delete, plus a TTL so a missed eviction
  can't leave stale data forever. Only DTOs are cached, never JPA entities. If Redis is down, errors are
  logged and requests fall back to the source instead of failing.
- **JWT resource server.** Tokens are verified with AuthService's public keys (`/oauth2/jwks`); the
  custom `roles` claim is mapped to authorities.
- Money uses `BigDecimal`; categories are matched case-insensitively and created on first use;
  list endpoints are paginated (max 100 per page) and load categories in the same query (no N+1).

## API

| Method | Path | Access |
|---|---|---|
| GET | `/products?page=0&size=20` | public |
| GET | `/products/{id}` | public (cached) |
| POST | `/products` | `ADMIN` |
| PUT | `/products/{id}` | `ADMIN` |
| DELETE | `/products/{id}` | `ADMIN` |
| GET | `/categories`, `/categories/{id}` | public |

Request body for POST/PUT:
```json
{ "name": "Phone", "description": "6.1-inch display", "category": "Electronics",
  "imageUrl": "https://example.com/phone.png", "price": 19999.00 }
```
Errors are returned as RFC 7807 problem details (400 validation, 401/403 auth, 404 not found, 502 upstream failure).

## Configuration

| Variable | Purpose |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | MySQL (default URL `jdbc:mysql://localhost:3306/ecomm_products`) |
| `REDIS_HOST`, `REDIS_PORT` | Redis (default `localhost:6379`) |
| `REDIS_TIMEOUT`, `REDIS_CONNECT_TIMEOUT` | Redis command / connect timeouts (default `500ms` / `1s`); keep them short so an outage falls back to the source quickly |
| `PRODUCT_SOURCE` | `db` (default) or `fakestore` |
| `AUTH_JWK_SET_URI` | AuthService key endpoint (default `http://localhost:5555/oauth2/jwks`) |
| `EUREKA_ENABLED`, `EUREKA_URL` | Service registry |

## Run

```bash
./mvnw clean test          # unit and security tests, no database or Redis needed
./mvnw spring-boot:run     # needs MySQL, Redis and AuthService
```

## Measuring the cache effect

With `PRODUCT_SOURCE=fakestore`, the first lookup goes to the external API and later ones are served from Redis:
```bash
curl -s -o /dev/null -w "%{time_total}s\n" http://localhost:8081/products/1   # cache miss
curl -s -o /dev/null -w "%{time_total}s\n" http://localhost:8081/products/1   # cache hit
```
