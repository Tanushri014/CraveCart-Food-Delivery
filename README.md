# Food Delivery Backend

A food delivery backend built as Java Spring Boot microservices, with Eureka service discovery, an API gateway, JWT authentication and MySQL. It runs with Docker Compose.

## Architecture

```mermaid
flowchart LR
    Client[Postman / Client] --> GW[API Gateway :8080]
    GW --> U[User :8081]
    GW --> R[Restaurant :8082]
    GW --> M[Menu :8083]
    GW --> O[Order :8084]
    GW --> D[Delivery :8085]
    U & R & M & O & D --> DB[(MySQL 8.4)]
    GW & U & R & M & O & D -. register .-> E[Eureka :8761]
```

| Service | Port | Database |
|---|---|---|
| eureka-server | 8761 | none |
| api-gateway | 8080 | none |
| user-service | 8081 | user_db |
| restaurant-service | 8082 | restaurant_db |
| menu-service | 8083 | menu_db |
| order-service | 8084 | order_db |
| delivery-service | 8085 | delivery_db |

## Prerequisites

- Docker Desktop
- Postman, for testing

## Setup

1. Create a `.env` file next to `docker-compose.yml`:

```
DB_USERNAME=root
DB_PASSWORD=change_me
JWT_SECRET=replace_with_a_long_random_string_of_32_plus_characters
```

Never commit this file. Add `.env` to `.gitignore`.

2. Build and start:

```bash
docker compose up -d --build
```

If a Dockerfile copies a JAR from `target/`, build that service with Maven first.

3. Wait about 3 to 4 minutes. On the development laptop, `user-service` took about 3 minutes to start.

4. Open http://localhost:8761 and check that the gateway and all five services show **UP**.

## API reference

Use the gateway, `http://localhost:8080`, as the base URL. Some requests in the Postman collection call service ports 8081 to 8083 directly. `Yes` under Token means send `Authorization: Bearer <token>`.

### Users and authentication

| Method | Path | Token | Purpose |
|---|---|---|---|
| POST | `/auth/register` | No | Register |
| POST | `/auth/login` | No | Log in and get a token |
| GET | `/users/me` | Yes | My profile |
| POST | `/users/me/addresses` | Yes | Add an address |
| GET | `/users/me/addresses` | Yes | List my addresses |

```json
{ "name": "Tanu", "email": "tanushri@example.com", "password": "password123", "phone": "9999999999", "role": "CUSTOMER" }
```

The collection uses the roles `CUSTOMER` and `DELIVERY_PARTNER`. For the owner role, use the exact name in the `Role` enum.

```json
{ "label": "Home", "addressLine": "Flat 12, ABC Apartments, Kothrud", "city": "Pune", "latitude": 18.5074, "longitude": 73.8077, "isDefault": true }
```

### Restaurants

| Method | Path | Token | Purpose |
|---|---|---|---|
| POST | `/restaurants` | Yes | Register a restaurant |
| GET | `/restaurants?city=Pune` | No | Find by city |
| GET | `/restaurants/{id}` | No | Restaurant details |
| GET | `/restaurants/mine` | Yes | My restaurants |

```json
{ "name": "Pizza Palace", "description": "Pizzas and pastas", "phone": "9999999999", "address": "FC Road", "city": "Pune", "latitude": 18.5236, "longitude": 73.8411, "openingTime": "10:00", "closingTime": "23:00" }
```

### Menu

| Method | Path | Token | Purpose |
|---|---|---|---|
| POST | `/menu-items` | Yes | Add a dish |
| PUT | `/menu-items/{id}` | Yes | Update a dish |
| PATCH | `/menu-items/{id}/availability?available=false` | Yes | Mark sold out or available |
| GET | `/restaurants/{id}/menu` | No | A restaurant's menu |
| GET | `/menu-items?ids=1,2` | No | Dishes by ID |

The collection calls `/menu-items` on port 8083. If it returns 404 on 8080, check the gateway routes.

```json
{ "name": "Margherita Pizza", "description": "Classic cheese pizza", "category": "PIZZA", "price": 199, "quantityGrams": 300 }
```

### Orders

| Method | Path | Token | Purpose |
|---|---|---|---|
| POST | `/orders/quote` | Yes | Get a quote |
| POST | `/orders` | Yes | Place an order |
| PATCH | `/orders/{id}/restaurant-status?status=ACCEPTED` | Yes | Owner accepts (later `PREPARING`) |
| GET | `/orders/available?city=Pune` | Yes | Orders available to partners |
| POST | `/orders/{id}/assign` | Yes | Partner takes an order |
| PATCH | `/orders/{id}/delivery-status?status=PICKED_UP` | Yes | Picked up (later `DELIVERED`) |
| PATCH | `/orders/{id}/payment` | Yes | Payment received |

```json
{ "restaurantId": 1, "addressId": 1, "items": [ { "menuItemId": 1, "quantity": 2 } ] }
```

### Delivery

| Method | Path | Token | Purpose |
|---|---|---|---|
| POST | `/delivery/partners` | Yes | Register as a partner |
| PATCH | `/delivery/partners/me/availability?available=true` | Yes | Set availability |
| GET | `/delivery/orders/available` | Yes | Available deliveries |
| POST | `/delivery/orders/{id}/accept` | Yes | Accept a delivery |

```json
{ "city": "Pune", "vehicleType": "Bike" }
```

## End-to-end test flow

1. Register and log in as an owner, a customer and a delivery partner.
2. Owner: register a restaurant and add dishes.
3. Customer: add an address, get a quote and place an order.
4. Owner: set the order to `ACCEPTED`, then `PREPARING`.
5. Partner: register, set availability and accept the order.
6. Partner: set `PICKED_UP`, record payment, then set `DELIVERED`.

Use the IDs returned by your own requests, and the token for the right role.

## Useful commands

| Task | Command |
|---|---|
| Container status | `docker compose ps -a` |
| Service logs | `docker compose logs --since 5m user-service` |
| Recreate after config changes | `docker compose up -d --force-recreate` |
| Rebuild after code changes | `docker compose up -d --build` |
| Stop, keeping data | `docker compose down` |
| Stop and **delete the database** | `docker compose down -v` |

## Troubleshooting

**`Access denied for user '${DB_USERNAME}'`**
The variable was not passed into the container. The fix was adding `DB_USERNAME: ${DB_USERNAME}` to the shared `x-env` block in `docker-compose.yml`. The `.env` file alone does not send values into containers.

**`Access denied for user 'root'`**
The password may differ from the one the MySQL volume was first created with.

**`400 Bad Request`**
Check the JSON field names and values, then the service logs.

**`503 Service Unavailable`**
The service may still be starting. Wait a minute and retry.

## Testing status

- [x] All services register with Eureka
- [x] Protected address API works through the gateway
- [ ] Restaurant and menu creation in Docker
- [ ] Order placement in Docker
- [ ] Delivery flow in Docker
