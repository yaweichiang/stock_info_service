# stock_info_service — Project Reference

## Overview
Spring Boot service that fetches Taiwan stock dividend information and sends push notifications to users via Line Bot (with a channel interface for future Discord support). Jenkins triggers checks on a schedule via `POST /api/dividend/check`.

## Stack
| Layer | Choice |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.3.x |
| Build | Maven |
| Database | PostgreSQL 15 (localhost:5432) |
| Migrations | Flyway (`src/main/resources/db/migration/`) |
| Notifications | Line Messaging API (direct HTTP, no SDK) |
| Data source | TWSE Open API (`openapi.twse.com.tw/v1`) |

## Package layout
```
com.yawei.stockinfoservice
├── controller/          REST endpoints
├── domain/              JPA entities
├── dto/                 Request / response / external API shapes
├── exception/           Custom exceptions + GlobalExceptionHandler
├── notification/        NotificationChannel interface + Line impl
├── repository/          Spring Data JPA repositories
└── service/             Business logic
```

## Key entities
| Table | Description |
|---|---|
| `users` | Registered users with their `line_user_id` |
| `user_stock` | Composite PK `(user_id, stock_code)` — each user's watchlist |
| `dividend_info` | Fetched dividend records; unique on `(stock_code, ex_dividend_date)` |
| `notification_log` | Dedup guard — unique on `(user_id, stock_code, ex_dividend_date, channel)` |

## REST API
| Method | Path | Description |
|---|---|---|
| POST | `/api/dividend/check` | Jenkins trigger — fetch + notify |
| GET | `/api/dividend/info/{stockCode}` | Dividend history for a stock |
| POST | `/api/users` | Register a user |
| GET | `/api/users` | List all users |
| GET | `/api/users/{id}` | Get user + watchlist |
| POST | `/api/users/{id}/stocks/{code}` | Add stock to watchlist |
| DELETE | `/api/users/{id}/stocks/{code}` | Remove stock from watchlist |

## Configuration (`application.yml`)
All sensitive values come from environment variables:

| Env var | Purpose | Default |
|---|---|---|
| `DB_USERNAME` | PostgreSQL username | `yawei` |
| `DB_PASSWORD` | PostgreSQL password | _(empty)_ |
| `LINE_CHANNEL_ACCESS_TOKEN` | Line Messaging API token | _(empty — notifications skip)_ |

## Adding a new notification channel
1. Implement `NotificationChannel` in `notification/`
2. Annotate with `@Component`
3. Spring auto-discovers it — no wiring needed

`DividendNotificationService` iterates over all `NotificationChannel` beans, so the new channel will receive messages automatically.

## Database migrations
- Files live in `src/main/resources/db/migration/`
- Naming: `V{n}__{description}.sql` (e.g. `V2__add_stock_name_index.sql`)
- Never edit an already-applied migration — create a new one

## Building & running
```bash
# Run locally (needs PostgreSQL running)
DB_PASSWORD=secret LINE_CHANNEL_ACCESS_TOKEN=xxx mvn spring-boot:run

# Build Docker image
docker build -t stock-info-service .

# Run container
docker run -p 8080:8080 \
  -e DB_PASSWORD=secret \
  -e LINE_CHANNEL_ACCESS_TOKEN=xxx \
  stock-info-service
```

## Jenkins integration
Configure a pipeline or freestyle job to call:
```
POST http://<host>:8080/api/dividend/check
```
No request body required. Response contains fetch/notification counts.

## External data source
- Primary: TWSE Open API `GET https://openapi.twse.com.tw/v1/exchangeReport/TWT49U`
- Returns current-year ex-dividend announcements for listed stocks
- OTC/TPEX support planned via `https://www.tpex.org.tw/openapi/v1/tpex_mainboard_exdividend_dates`
- The `DividendFetchService` handles field mapping and date parsing; null/`--` values are treated as zero/null

## Development conventions
- No comments unless the *why* is non-obvious
- No `@Transactional` on repository methods — annotate service methods only
- Notification dedup is enforced by `notification_log` unique constraint (not in-memory)
- Errors in a single notification do not abort the batch; they are logged and the loop continues
- `RestClient` (Spring 6.1+) for all outbound HTTP calls — no `WebClient`, no `RestTemplate`
