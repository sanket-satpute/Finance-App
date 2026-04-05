# Finance Data Processing and Access Control Backend

A Spring Boot backend for a finance dashboard system supporting financial record management, role-based access control, and summary analytics.

## Tech Stack

- **Java 21** with **Spring Boot 4.0.5**
- **Spring Security** with JWT authentication (stateless)
- **Spring Data JPA** with **MySQL**
- **Bean Validation** (Jakarta Validation)
- **Swagger/OpenAPI 3** for API documentation
- **Lombok** for boilerplate reduction
- **BCrypt** for password hashing

## Prerequisites

- Java 21+
- Maven 3.9+
- MySQL 8.0+

## Setup & Run

1. **Create the MySQL database:**
   ```sql
   CREATE DATABASE finance_db;
   ```

2. **Configure database credentials** in `src/main/resources/application.yaml` if different from defaults:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/finance_db
       username: root
       password: root
   ```

3. **Build and run:**
   ```bash
   ./mvnw spring-boot:run
   ```
   On Windows:
   ```bash
   mvnw.cmd spring-boot:run
   ```

4. **Access the API documentation:**
   - Swagger UI: `http://localhost:8080/swagger-ui/index.html`
   - OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## API Endpoints

### Authentication
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/login` | Public | Login and receive JWT token |

### User Management (Admin only)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users` | Create a new user |
| GET | `/api/users` | List all users |
| PUT | `/api/users/{id}` | Update a user |
| PATCH | `/api/users/{id}/status?status=ACTIVE` | Activate/deactivate a user |
| PATCH | `/api/users/{id}/role?role=ANALYST` | Assign a role to a user |

### Financial Records
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/records` | Admin, Analyst | Create a record |
| GET | `/api/records` | Admin, Analyst, Viewer | List all records |
| GET | `/api/records/filter?category=SALARY&type=INCOME&startDate=2026-01-01&endDate=2026-12-31` | Authenticated | Filter records |
| PUT | `/api/records/{id}` | Admin | Update a record |
| DELETE | `/api/records/{id}` | Admin | Delete a record |

### Dashboard (Admin, Analyst, Viewer)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/dashboard/summary` | Total income, expenses, net balance, category breakdown |
| GET | `/api/dashboard/trends` | Monthly income/expense trends (last 6 months) |
| GET | `/api/dashboard/recent?count=10` | Recent financial activity |

## Roles & Permissions

| Action | Admin | Analyst | Viewer |
|--------|-------|---------|--------|
| Manage users | ✅ | ❌ | ❌ |
| Create/update/delete records | ✅ | ❌ | ❌ |
| Create records | ✅ | ✅ | ❌ |
| View records | ✅ | ✅ | ✅ |
| View dashboard | ✅ | ✅ | ✅ |

## Authentication Flow

1. **Create a user** via `POST /api/users` (first user must be seeded manually or via an unprotected initial setup).
2. **Login** via `POST /api/auth/login` with email and password.
3. **Use the JWT token** in subsequent requests:
   ```
   Authorization: Bearer <token>
   ```
   Tokens expire after 24 hours.

## Data Model

### User
| Field | Type | Constraints |
|-------|------|-------------|
| id | Long | Auto-generated |
| name | String | Required |
| email | String | Required, valid email, unique |
| password | String | Min 8 characters, stored as BCrypt hash |
| role | Enum | ADMIN, ANALYST, VIEWER |
| status | Enum | ACTIVE, INACTIVE |
| createdAt | Date | |

### FinancialRecord
| Field | Type | Constraints |
|-------|------|-------------|
| id | Long | Auto-generated |
| type | Enum | INCOME, EXPENSE (required) |
| amount | double | Must be positive |
| category | Enum | SALARY, GROCERIES, ENTERTAINMENT, RENT, UTILITIES (required) |
| date | Date | Required, cannot be in the future |
| note | String | Max 255 characters |
| createdBy | String | Required |
| createdAt | String | |

## Assumptions & Design Decisions

1. **MySQL** was chosen as the database for relational data modeling with proper foreign key support potential.
2. **Stateless JWT** is used instead of session-based auth — each request is independently authenticated, making the API suitable for frontend/mobile clients.
3. **Password hashing** uses BCrypt via Spring Security's `PasswordEncoder`.
4. **Role-based access** is enforced at the method level using `@PreAuthorize` annotations, keeping authorization logic close to the endpoints.
5. **Validation** is handled via Jakarta Bean Validation annotations on model classes, triggered by `@Valid` on controller parameters.
6. **Global exception handling** provides consistent error responses across all endpoints with timestamp, status code, error type, and detailed messages.
7. **Dashboard queries** use JPQL and native SQL for aggregation (sums, grouping) to keep computation in the database rather than in application code.
8. **JPA `ddl-auto: update`** is used for automatic schema management during development.

## Error Response Format

All errors follow a consistent structure:
```json
{
    "timeStamp": "2026-04-05T14:30:00",
    "status": 400,
    "error": "Validation Failed",
    "details": [
        "name: Name is required",
        "email: Please provide a valid email address"
    ]
}
```

## Project Structure

```
src/main/java/com/finance/FinanceApp/
├── config/          # Security and OpenAPI configuration
├── controller/      # REST API endpoints
├── dto/             # Data Transfer Objects
├── enums/           # Role, Status, Type, Category enums
├── exception/       # Custom exceptions and global handler
├── model/           # JPA entity classes
├── repository/      # Spring Data JPA repositories
├── security/        # JWT utility and auth filter
└── service/         # Business logic layer
```
