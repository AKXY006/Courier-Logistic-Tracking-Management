# Courier Logistic Tracking System — Backend

REST API backend for a courier/logistics operation: customers, warehouses,
delivery agents, shipments, parcels, payments and tracking history.

Built with **Java 21**, **Spring Boot 4.1**, **Spring Data JPA / Hibernate**,
**MySQL**, **Bean Validation**, and **springdoc OpenAPI**.

---

## 1. Prerequisites

- Java 21 (JDK)
- MySQL 8.x running on `localhost:3306`
- Maven wrapper (`mvnw`) is included, so Maven does not need to be installed
- Eclipse / IntelliJ and Postman for testing (optional)

---

## 2. Database

The application creates the database and tables automatically on startup:

- Database URL default: `jdbc:mysql://localhost:3306/courier_logistics`
- `createDatabaseIfNotExist=true` is included, so MySQL creates the database
  automatically if the configured user has permission.
- Hibernate `ddl-auto=update` creates/updates the tables from the entities.

If auto-creating the database is not permitted, create it manually:

```sql
CREATE DATABASE courier_logistics CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Change the credentials in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/courier_logistics?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: root
```

You can also override them without editing the file by setting the environment
variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

---

## 3. Running the application

### From Eclipse

1. Import the project as an existing Maven project.
2. Wait for Maven to download dependencies.
3. Open `CourierLogisticTrackingSystemApplication.java` and run it as a
   **Java Application**.
4. The embedded Tomcat starts on `http://localhost:8080`.

### From the command line

```bat
.\mvnw.cmd spring-boot:run
```

Or build and run the JAR:

```bat
.\mvnw.cmd clean package
java -jar target\courier-logistic-tracking-system-0.0.1-SNAPSHOT.jar
```

### Useful URLs

| Purpose | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| Health check | `http://localhost:8080/actuator/health` |

---

## 4. API conventions

- Base path: `/api/v1`
- All `/api/v1/**` endpoints require HTTP Basic authentication (see section 5).
- Success responses use a consistent envelope:

```json
{
  "success": true,
  "message": "Customer created successfully.",
  "data": { }
}
```

- Errors follow RFC 9457 (`application/problem+json`):

```json
{
  "type": "about:blank",
  "title": "Validation Failed",
  "status": 400,
  "detail": "Request validation failed",
  "instance": "/api/v1/customers",
  "timestamp": "2026-01-01T10:00:00Z",
  "errors": {
    "customerEmail": "Enter a valid email address"
  }
}
```

- List endpoints are paginated:
  `?page=0&size=20&sort=createdAt,desc`
- Maximum page size is 100.
- Unknown fields and invalid enum values are rejected with `400`.
- Writes are transactional; money and ratings use `BigDecimal`.

---

## 5. Security (fresher level)

The API uses **Spring Security with HTTP Basic authentication** and two
in-memory users:

| Username | Password | Role | Permissions |
|---|---|---|---|
| `admin` | `admin123` | `ADMIN` | Read + create/update/delete |
| `user` | `user123` | `USER` | Read only |

- Public URLs: `/actuator/health`, `/v3/api-docs/**`, `/swagger-ui/**`
- Everything under `/api/v1/**` is protected.
- `GET` requests are allowed for both roles.
- `POST`, `PATCH`, `PUT`, `DELETE` requests are allowed for `ADMIN` only.
- CSRF protection is disabled because this is a stateless REST API (no
  browser sessions or cookies).
- `401 Unauthorized` = username/password missing or wrong.
- `403 Forbidden` = authenticated, but the role is not allowed to do that action.

### Using it in Postman

1. Open the **Authorization** tab of the request.
2. Select type **Basic Auth**.
3. Enter `admin` / `admin123` (or `user` / `user123` for read-only testing).
4. Send the request.

The user list is kept in memory in `config/SecurityConfig.java` for learning
purposes. Later, this can be replaced with users stored in MySQL and JWT tokens.

---

## 6. Endpoints

### Customers — `/api/v1/customers`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Create a customer |
| GET | `/` | List customers (paginated) |
| GET | `/{customerId}` | Get a customer |
| GET | `/by-email/{email}` | Find by email |
| GET | `/by-phone/{phoneNumber}` | Find by phone |
| PATCH | `/{customerId}` | Partially update |
| DELETE | `/{customerId}` | Delete (blocked if shipments exist) |

### Warehouses — `/api/v1/warehouses`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Create a warehouse |
| GET | `/` | List; optional `location` or `capacity` filter |
| GET | `/{warehouseId}` | Get a warehouse |
| PATCH | `/{warehouseId}` | Partially update |
| DELETE | `/{warehouseId}` | Delete (blocked if shipments exist) |

### Delivery agents — `/api/v1/delivery-agents`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Create an agent |
| GET | `/` | List agents (paginated) |
| GET | `/{deliveryId}` | Get an agent |
| GET | `/by-phone/{phoneNumber}` | Find by phone |
| GET | `/by-vehicle/{vehicleNumber}` | Find by vehicle |
| GET | `/by-rating/{rating}` | Filter by rating |
| PATCH | `/{deliveryId}` | Partially update |
| DELETE | `/{deliveryId}` | Delete (blocked if shipments exist) |

### Shipments — `/api/v1/shipments`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Create a shipment (creates parcel + payment) |
| GET | `/` | List shipments (paginated) |
| GET | `/{shipmentId}` | Get a shipment |
| GET | `/tracking/{trackingNumber}` | Find by tracking number |
| GET | `/customer/{customerId}` | Shipments for a customer |
| GET | `/warehouse/{warehouseId}` | Shipments for a warehouse |
| GET | `/delivery-agent/{deliveryAgentId}` | Shipments for an agent |
| GET | `/status/{status}` | Filter by shipment status |
| GET | `/route?source=...&destination=...` | Filter by route |
| GET | `/delivery-date/{yyyy-MM-dd}` | Filter by delivery date |
| PATCH | `/{shipmentId}/status` | Update status (validated transitions) |
| PATCH | `/{shipmentId}/delivery-agent` | Reassign delivery agent |
| PATCH | `/{shipmentId}/warehouse` | Reassign warehouse |
| GET | `/{shipmentId}/tracking-history` | Paginated tracking events |
| POST | `/{shipmentId}/tracking-history` | Add a tracking event |
| DELETE | `/{shipmentId}` | Delete shipment, parcel, payment and history |

Shipment status lifecycle:

```
PENDING -> PICKED_UP -> IN_TRANSIT -> OUT_FOR_DELIVERY -> DELIVERED
   |           |             |               |
   +-----------+-------------+---------------+----> CANCELLED
```

### Payments — `/api/v1/payments`

| Method | Path | Description |
|---|---|---|
| GET | `/` | List payments |
| GET | `/{paymentId}` | Get a payment |
| PATCH | `/{paymentId}/status` | Update payment status |
| DELETE | `/{paymentId}` | Delete an unlinked payment |

### Parcels — `/api/v1/parcels`

| Method | Path | Description |
|---|---|---|
| GET | `/` | List parcels |
| GET | `/{parcelId}` | Get a parcel |
| GET | `/type/{parcelType}` | Filter by type |
| DELETE | `/{parcelId}` | Delete an unlinked parcel |

### Tracking history — `/api/v1/tracking-history`

| Method | Path | Description |
|---|---|---|
| GET | `/` | List tracking events |
| GET | `/{trackingHistoryId}` | Get an event |
| GET | `/status/{status}` | Filter by tracking status |
| GET | `/tracking/{trackingNumber}` | Events for a tracking number |
| DELETE | `/{trackingHistoryId}` | Delete an event |

---

## 7. Postman examples

> All examples below need **Basic Auth** (`admin` / `admin123`).

### Create a customer

```http
POST http://localhost:8080/api/v1/customers
Authorization: Basic YWRtaW46YWRtaW4xMjM=
Content-Type: application/json
```

```json
{
  "customerName": "Asha Rao",
  "customerEmail": "asha@example.com",
  "customerPhoneNumber": "9876543210",
  "customerAddress": "12 MG Road, Bengaluru"
}
```

### Create a shipment

The shipping amount is calculated on the server from `weight` and
`parcel.fragile`; it must **not** be sent by the client.

```http
POST http://localhost:8080/api/v1/shipments
Content-Type: application/json
```

```json
{
  "trackingNumber": "TRK-100001",
  "source": "Bengaluru",
  "destination": "Mumbai",
  "weight": 3,
  "deliveryDate": "2026-12-20",
  "customerId": 1,
  "warehouseId": 1,
  "deliveryAgentId": 1,
  "payment": {
    "paymentType": "UPI"
  },
  "parcel": {
    "parcelType": "ELECTRONICS",
    "fragile": false,
    "dimension": 2.5
  }
}
```

### Update shipment status

```http
PATCH http://localhost:8080/api/v1/shipments/1/status
Content-Type: application/json
```

```json
{
  "status": "PICKED_UP"
}
```

### Add a tracking event

```http
POST http://localhost:8080/api/v1/shipments/1/tracking-history
Content-Type: application/json
```

```json
{
  "location": "Bengaluru hub",
  "remarks": "Parcel picked up by courier",
  "trackingStatus": "PICKED_UP"
}
```

---

## 8. Validation rules (highlights)

- Email must be a valid address; phone numbers must be 10 digits.
- Customer email and phone number are unique.
- Warehouse phone number is unique; capacity must be positive.
- Delivery agent phone/vehicle numbers are unique; rating is between 0 and 5.
- Tracking number: 6–30 letters, digits or hyphens, unique.
- Shipment weight > 0; delivery date must be today or later.
- Only available delivery agents can be assigned.
- Shipment status changes follow the lifecycle above; terminal states cannot change.
- Payment status can only be updated through the dedicated endpoint.
- Resources referenced by shipments cannot be deleted.

---

## 9. Tests

```bat
.\mvnw.cmd test
```

Tests use an in-memory H2 database in MySQL compatibility mode, so MySQL is not
required to run them.

---

## 10. Project structure

```
src/main/java/com/logistic/courier
├── config/       CORS, OpenAPI and Spring Security configuration
├── controller/   REST controllers (/api/v1)
├── dto/          Request/response records + validation
├── entity/       JPA entities and enums
├── exception/    Domain exceptions + RFC 9457 handler
├── mapper/       Entity-to-DTO mappers
├── repository/   Spring Data JPA repositories
└── service/      Business logic and transaction boundaries
```

---

## Author

**Akshay**
