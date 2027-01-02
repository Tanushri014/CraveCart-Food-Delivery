# CraveCart: Food Ordering and Delivery

A food delivery app with a React frontend and Java Spring Boot microservices. It uses Eureka service discovery, an API gateway, JWT authentication and MySQL. The backend runs with Docker Compose.

## Features

- **Customer:** register, log in, save addresses, search restaurants by city, use a cart, check out and follow order status
- **Restaurant owner:** register and edit the restaurant, manage dishes, accept or reject orders and start preparation
- **Delivery partner:** create a profile, go online, accept deliveries and update delivery and payment status

## Architecture

```mermaid
flowchart LR
    UI[React app :5173] --> GW[API Gateway :8080]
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
- Node.js 22.12 or newer
- Postman, optional, for testing APIs

## Setup

### Backend

1. Create a `.env` file next to `docker-compose.yml`:

```
DB_USERNAME=root
DB_PASSWORD=change_me
JWT_SECRET=replace_with_a_long_random_string_of_32_plus_characters
```

Never commit this file.

2. Build and start:

```bash
docker compose up -d --build
```

3. Wait about 3 to 8 minutes, then open http://localhost:8761 and check that the gateway and all five services show **UP**.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The Vite dev server forwards `/api` requests to the gateway on port 8080.

## Order flow

| Status | Set by |
|---|---|
| PLACED | Customer |
| ACCEPTED or REJECTED | Restaurant owner |
| PARTNER_ASSIGNED | Delivery partner |
| PREPARING | Restaurant owner |
| PICKED_UP | Delivery partner |
| DELIVERED (after payment is PAID) | Delivery partner |

An accepted order is CANCELLED if no partner takes it within 10 minutes. A partner only sees orders in their own city. Payment is on delivery.

## API reference

Base URL: `http://localhost:8080`. `Token` means send `Authorization: Bearer <token>`.

### Users and authentication

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Register |
| POST | `/auth/login` | Public | Log in and get a token |
| GET | `/users/me` | Token | My user ID |
| POST | `/users/me/addresses` | Token | Add an address |
| GET | `/users/me/addresses` | Token | List my addresses |
| GET | `/users/me/addresses/{id}` | Token | One address |

Roles: `CUSTOMER`, `RESTAURANT_OWNER`, `DELIVERY_PARTNER`. Passwords need 8 to 72 characters and phone numbers 10 digits.

### Restaurants

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/restaurants?city=Pune` | Public | Find by city |
| GET | `/restaurants/{id}` | Public | Restaurant details |
| GET | `/restaurants/mine` | Owner | My restaurant |
| POST | `/restaurants` | Owner | Register a restaurant |
| PUT | `/restaurants/{id}` | Owner | Update my restaurant |

### Menu

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/restaurants/{id}/menu` | Public | A restaurant's menu |
| GET | `/menu-items?ids=1,2` | Service use | Dishes by ID |
| POST | `/menu-items` | Owner | Add a dish |
| PUT | `/menu-items/{id}` | Owner | Update a dish |
| PATCH | `/menu-items/{id}/availability?available=false` | Owner | Mark sold out or available |

### Orders

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/orders/quote` | Customer | Get a quote |
| POST | `/orders` | Customer | Place an order |
| GET | `/orders/my` | Customer | My orders |
| GET | `/orders/{id}` | Customer | One of my orders |
| GET | `/orders/restaurant/{restaurantId}` | Owner | Orders for my restaurant |
| PATCH | `/orders/{id}/restaurant-status?status=ACCEPTED` | Owner | `ACCEPTED`, `REJECTED` (with `reason`) or `PREPARING` |
| GET | `/orders/available?city=Pune` | Partner | Orders waiting for a partner |
| POST | `/orders/{id}/assign` | Partner | Take an order |
| GET | `/orders/assigned` | Partner | Orders assigned to me |
| PATCH | `/orders/{id}/delivery-status?status=PICKED_UP` | Partner | `PICKED_UP` or `DELIVERED` |
| PATCH | `/orders/{id}/payment` | Partner | Confirm payment received |

### Delivery

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/delivery/partners` | Partner | Create my profile |
| PATCH | `/delivery/partners/me/availability?available=true` | Partner | Go online or offline |
| GET | `/delivery/orders/available` | Partner | Waiting orders in my city |
| POST | `/delivery/orders/{id}/accept` | Partner | Accept a delivery |
| GET | `/delivery/charge` | Customer | Calculate the delivery charge |

## Sample request bodies

Register:

```json
{ "name": "Tanu", "email": "tanushri@example.com", "password": "password123", "phone": "9999999999", "role": "CUSTOMER" }
```

Add an address:

```json
{ "label": "Home", "addressLine": "Flat 12, ABC Apartments, Kothrud", "city": "Pune", "latitude": 18.5074, "longitude": 73.8077, "isDefault": true }
```

Register a restaurant:

```json
{ "name": "Pizza Palace", "description": "Pizzas and pastas", "phone": "9999999999", "address": "FC Road", "city": "Pune", "latitude": 18.5236, "longitude": 73.8411, "openingTime": "10:00", "closingTime": "23:00" }
```

Add a dish:

```json
{ "name": "Margherita Pizza", "description": "Classic cheese pizza", "category": "PIZZA", "price": 199, "quantityGrams": 300 }
```

Get a quote or place an order:

```json
{ "restaurantId": 1, "addressId": 1, "items": [ { "menuItemId": 1, "quantity": 2 } ] }
```

Create a delivery partner profile:

```json
{ "city": "Pune", "vehicleType": "Bike" }
```

## End-to-end test flow

1. Register an owner, a customer and a delivery partner.
2. Owner: register a restaurant and add dishes.
3. Customer: add an address and place an order.
4. Owner: accept the order.
5. Partner: create a profile, go online and accept the delivery.
6. Owner: start preparing.
7. Partner: mark picked up, confirm payment, then mark delivered.

Use a separate browser or private window for each role.

## Useful commands

| Task | Command |
|---|---|
| Container status | `docker compose ps -a` |
| Service logs | `docker compose logs --since 5m user-service` |
| Rebuild one service | `docker compose up -d --build order-service` |
| Stop, keeping data | `docker compose down` |
| Stop and **delete the database** | `docker compose down -v` |

## Troubleshooting

- **`failed to connect to the docker API`:** start Docker Desktop and wait for "Engine running".
- **`Access denied for user`:** check that the `.env` values are passed in `docker-compose.yml`. The password may also differ from the one the MySQL volume was first created with.
- **`503 Service Unavailable`:** the service may still be starting. Wait a minute and retry.

## Testing status

Checked by hand:

- [x] All services register with Eureka
- [x] Registration, login and protected pages
- [x] Restaurant and menu management
- [x] Order placement
- [x] Delivery flow

## Known limitations

- There is no delivery distance limit, so faraway addresses get very high charges.
- Saved addresses cannot be edited or deleted.
- The JWT is stored in `localStorage`.
- Ratings, online payment and live tracking are not built yet.


Menu table:
| DELETE | `/menu-items/{id}` | Owner | Delete a dish |

Orders table:

| PATCH | `/orders/{id}/cancel` | Customer | Cancel before preparation starts |


A customer can cancel an order until the restaurant starts preparing it