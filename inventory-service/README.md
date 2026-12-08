# PawCart Inventory Service

Spring Boot microservice that owns stock levels and distribution centres for PawCart. The primary PawCart app (port 8080) calls it with `RestTemplate`.

- Port: **8081**
- Database: its own H2 file DB (`./data/inventory`), console at http://localhost:8081/h2-console
- Sample data loaded from `data.sql` on every start
- Built by: Gianni Romano

## Run
From the `inventory-service` folder: `mvn spring-boot:run`, or in VS Code run `InventoryServiceApplication`.
Check it with http://localhost:8081/api/ping.

## API

| Method and path | Purpose | Success | Errors |
|---|---|---|---|
| `GET /api/stock-levels?centreId=&itemId=&status=` | List, filters optional (`status` is OK, LOW or OUT) | 200 | 400 |
| `GET /api/stock-levels/{id}` | One record | 200 | 404 |
| `POST /api/stock-levels` | Create | 201 | 400, 404 centre, 409 duplicate |
| `PUT /api/stock-levels/{id}` | Replace | 200 | 400, 404, 409 |
| `DELETE /api/stock-levels/{id}` | Delete | 204 | 404 |
| `DELETE /api/stock-levels/by-item/{itemId}` | Delete all stock for an item | 204 | |
| `PATCH /api/stock-levels/{id}/adjust` | Body `{"delta": -5}`; adds or removes units | 200 | 404, 409 if negative |
| `GET /api/stock/summary?centreId=&lowOnly=` | Custom aggregation: totals, per-centre counts, low-stock items | 200 | 404 centre |
| `GET /api/centres`, `GET /api/centres/{id}` | Read centres | 200 | 404 |
| `POST /api/centres`, `PUT /api/centres/{id}` | Create or update a centre | 201 or 200 | 400, 404 |
| `DELETE /api/centres/{id}` | Delete a centre | 204 | 404, 409 if it has stock |
| `GET /api/ping` | Health check | 200 | |

Status rule: `OUT` if quantity is 0, `LOW` if quantity is at or below `reorderLevel`, otherwise `OK`.
Errors return `{timestamp, status, error, message, fieldErrors?}`.
`lowOnly=true` limits the summary calculation to LOW and OUT lines.

Example requests are in `api-tests.http` (VS Code REST Client extension).
