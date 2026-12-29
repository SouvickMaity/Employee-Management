# Employee Management System

A REST API for managing employees, built with Java 17 and Spring Boot, with a React frontend. It provides JWT login, two roles (Admin and User), pagination, sorting and soft delete.

## Features

- Create, view, update and delete employees
- Search by name, filter by department and status
- Pagination and sorting on the employee list
- JWT authentication and role-based authorization
- Soft delete
- Input validation and global exception handling
- Duplicate email and mobile number protection

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 4.2.1, Spring Web, Spring Security |
| Data | Spring Data JPA, Hibernate, PostgreSQL |
| Validation | Jakarta Bean Validation |
| Build | Maven |
| Frontend | React, Vite |

## Architecture

```mermaid
flowchart TD
    UI[React frontend :3000] -->|JSON over HTTP with JWT| SEC[Spring Security filter]
    SEC --> CON[Controllers]
    CON --> SER[Services]
    SER --> REP[Repositories]
    REP --> DB[(PostgreSQL)]
    CON -.errors.-> EX[GlobalExceptionHandler]
```

| Layer | Responsibility |
|---|---|
| Controller | Receives requests, validates input, returns responses |
| Service | Business rules, password hashing, token creation |
| Repository | Database queries |
| Entity | Maps the `employees` table |
| DTO | Request and response objects, so entities are not exposed |
| Exception | Custom exceptions and one global handler |
| Config | Security, CORS and first admin creation |

### Login flow

1. The client sends email and password to `POST /api/auth/login`.
2. The server checks the BCrypt password hash and that the account is ACTIVE.
3. It returns a JWT valid for 8 hours, along with the user's role.
4. The client sends `Authorization: Bearer <token>` with each request.
5. The server reads the current role and status from the database on every request.

## Project structure

```
employee-management/
  src/main/java/com/example/employee/
    config/       SecurityConfig, AdminSeeder
    controller/   AuthController, EmployeeController
    dto/          request and response records
    entity/       Employee, EmployeeStatus, Role
    exception/    custom exceptions, GlobalExceptionHandler
    repository/   EmployeeRepository
    service/      AuthService, EmployeeService
  src/main/resources/application.yml
  schema.sql
  migration-login.sql
  postman/

employee-ui/
  src/
    api/          auth, HTTP client, employee calls
    components/   form, table, filters, pagination, API log
    hooks/        useEmployees
    pages/        Login, AdminDashboard, Profile
    styles/
```

## Setup

### Prerequisites

- JDK 17
- Maven
- PostgreSQL
- Node.js 20.19+ or 22.12+

### 1. Database

```bash
createdb -U postgres employee_db
psql -U postgres -d employee_db -f employee-management/schema.sql
```

For a database created before login was added, run `migration-login.sql` instead of `schema.sql`.

Then run this once for the unique rules and search indexes:

```sql
CREATE UNIQUE INDEX IF NOT EXISTS uk_employee_mobile ON employees (mobile_number);
CREATE UNIQUE INDEX IF NOT EXISTS uk_employee_email ON employees (LOWER(email));

CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE INDEX IF NOT EXISTS idx_employee_name ON employees USING gin (upper(name) gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_employee_department ON employees (upper(department));
CREATE INDEX IF NOT EXISTS idx_employee_email_upper ON employees (upper(email));
```

### 2. Environment variables

| Variable | Required | Description |
|---|---|---|
| `DB_USERNAME` | No | Defaults to `postgres` |
| `DB_PASSWORD` | Yes | PostgreSQL password |
| `JWT_SECRET` | Yes | Random text, at least 32 characters |
| `ADMIN_EMAIL` | No | Defaults to `admin@example.com` |
| `ADMIN_PASSWORD` | First run | At least 8 characters |

### 3. Run the backend

```bash
cd employee-management
mvn spring-boot:run
```

The API runs at `http://localhost:8080`. On first start, an admin account is created if none exists.

### 4. Run the frontend

```bash
cd employee-ui
npm install
npm run dev
```

Open `http://localhost:3000` and sign in with the admin account.

## Roles

| Action | Admin | User |
|---|---|---|
| Manage all employees | Yes | No |
| View own profile | Yes | Yes |
| Update own name, mobile and password | Yes | Yes |
| View and search own department (no salaries) | Yes | Yes |

Admins cannot delete, demote or deactivate themselves.

## API reference

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Log in and get a token |
| POST | `/api/employees` | Admin | Create employee |
| GET | `/api/employees` | Admin | List employees (paginated) |
| GET | `/api/employees?status=ACTIVE` | Admin | Filter by status |
| GET | `/api/employees/{id}` | Admin | Get by ID |
| GET | `/api/employees/search?name=` | Admin | Search by name |
| GET | `/api/employees/department/{department}` | Admin | Filter by department |
| PUT | `/api/employees/{id}` | Admin | Update employee |
| DELETE | `/api/employees/{id}` | Admin | Soft delete employee |
| GET | `/api/employees/me` | Signed in | Own profile |
| PUT | `/api/employees/me` | Signed in | Update own profile |
| GET | `/api/employees/colleagues?name=` | Signed in | Own department |

Pagination and sorting: `/api/employees?page=0&size=10&sort=name,asc`

### Sample requests

Login:

```json
{ "email": "admin@example.com", "password": "your-admin-password" }
```

Create employee:

```json
{
  "name": "Asha Sen",
  "email": "asha@example.com",
  "mobileNumber": "9876543210",
  "department": "Engineering",
  "designation": "Developer",
  "salary": 55000,
  "joiningDate": "2026-01-15",
  "status": "ACTIVE",
  "password": "changeme123",
  "role": "USER"
}
```

### Status codes

| Code | Meaning |
|---|---|
| 200 / 201 / 204 | Success / created / deleted |
| 400 | Invalid input |
| 401 | Not signed in or wrong credentials |
| 403 | Not allowed for this role |
| 404 | Employee not found |
| 409 | Duplicate data |

## Database design

Table `employees`:

| Column | Type | Rules |
|---|---|---|
| `id` | BIGINT | Primary key, auto-generated |
| `name` | VARCHAR(100) | Required |
| `email` | VARCHAR(150) | Required, unique |
| `mobile_number` | VARCHAR(10) | Required, unique (index) |
| `department` | VARCHAR(100) | Required |
| `designation` | VARCHAR(100) | Required |
| `salary` | NUMERIC(12,2) | Greater than zero |
| `joining_date` | DATE | Required |
| `status` | VARCHAR(10) | ACTIVE or INACTIVE |
| `password_hash` | VARCHAR(100) | BCrypt hash |
| `role` | VARCHAR(10) | ADMIN or USER |
| `deleted` | BOOLEAN | Soft delete flag |

## Soft delete

- Deleting an employee does not remove the row from the database.
- `DELETE /api/employees/{id}` sets the `deleted` column to `true` and returns `204 No Content`.
- Deleted employees are hidden from lists, search, filters and lookup by ID, which returns `404 Not Found`.
- A deleted employee can no longer sign in.
- Their email and mobile number stay reserved and cannot be reused.
- It is implemented with Hibernate's `@SQLDelete` and `@SQLRestriction` annotations on the `Employee` entity.
- A record can be restored directly in the database:
  `UPDATE employees SET deleted = false WHERE id = <employee_id>;`

## Assumptions

- Mobile numbers are 10 digits starting with 6 to 9.
- Emails are stored in lowercase.
- A soft-deleted employee's email and mobile number stay reserved.
- Search, department filter and colleague list are not paginated.

## API testing

Import `employee-management/postman/employee-api.postman_collection.json` into Postman. Put your admin password in the Login request and run it first; the token is then applied to the other requests.

# Employee Management API Documentation

**Base URL:** `http://localhost:8080`
**Format:** JSON

## Authentication

All endpoints except login need this header:

```
Authorization: Bearer <token>
```

Tokens last 8 hours. Send `Content-Type: application/json` with request bodies.

## Endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/login` | Public |
| POST | `/api/employees` | Admin |
| GET | `/api/employees` | Admin |
| GET | `/api/employees/{id}` | Admin |
| GET | `/api/employees/search?name=` | Admin |
| GET | `/api/employees/department/{department}` | Admin |
| PUT | `/api/employees/{id}` | Admin |
| DELETE | `/api/employees/{id}` | Admin |
| GET | `/api/employees/me` | Signed in |
| PUT | `/api/employees/me` | Signed in |
| GET | `/api/employees/colleagues?name=` | Signed in |

## Objects

### Employee request

| Field | Type | Rules |
|---|---|---|
| `name` | string | Required, max 100 |
| `email` | string | Required, valid email, max 150, unique |
| `mobileNumber` | string | Required, 10 digits starting with 6-9, unique |
| `department` | string | Required, max 100 |
| `designation` | string | Required, max 100 |
| `salary` | number | Required, above 0, up to 10 digits and 2 decimals |
| `joiningDate` | date | Required, `YYYY-MM-DD` |
| `status` | string | Required, `ACTIVE` or `INACTIVE` |
| `password` | string | 8-72 characters. Required on create, optional on update |
| `role` | string | Optional, `ADMIN` or `USER` (default `USER`) |

### Employee response

```json
{
  "id": 2,
  "name": "Asha Sen",
  "email": "asha@example.com",
  "mobileNumber": "9876543210",
  "department": "Engineering",
  "designation": "Developer",
  "salary": 55000.00,
  "joiningDate": "2026-01-15",
  "status": "ACTIVE",
  "role": "USER"
}
```

---

## 1. Login

`POST /api/auth/login`

```json
{ "email": "admin@example.com", "password": "your-password" }
```

**200 OK**

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9...", "role": "ADMIN" }
```

**Errors:** `400` blank fields, `401` wrong credentials or inactive account.

## 2. Create employee

`POST /api/employees`

```json
{
  "name": "Asha Sen",
  "email": "asha@example.com",
  "mobileNumber": "9876543210",
  "department": "Engineering",
  "designation": "Developer",
  "salary": 55000,
  "joiningDate": "2026-01-15",
  "status": "ACTIVE",
  "password": "changeme123",
  "role": "USER"
}
```

**201 Created:** employee response.
**Errors:** `400` invalid input or missing password, `409` duplicate email or mobile number.

## 3. List employees

`GET /api/employees`

| Query parameter | Default | Description |
|---|---|---|
| `status` | all | `ACTIVE` or `INACTIVE` |
| `page` | 0 | Page number, starting at 0 |
| `size` | 20 | Records per page |
| `sort` | none | For example `name,asc` or `salary,desc` |

Example: `GET /api/employees?status=ACTIVE&page=0&size=10&sort=name,asc`

**200 OK**

```json
{
  "content": [ { "id": 2, "name": "Asha Sen", "...": "other fields" } ],
  "page": { "size": 10, "number": 0, "totalElements": 1, "totalPages": 1 }
}
```

## 4. Get employee by ID

`GET /api/employees/{id}`

**200 OK:** employee response.
**Errors:** `400` ID is not a number, `404` not found.

## 5. Search by name

`GET /api/employees/search?name=ash`

Matches part of a name, ignoring case.

**200 OK:** array of employee responses, empty if none match.
**Errors:** `400` `name` parameter missing.

## 6. Filter by department

`GET /api/employees/department/Engineering`

Matches the whole department name, ignoring case.

**200 OK:** array of employee responses.

## 7. Update employee

`PUT /api/employees/{id}`

Send the full employee request. Leave out `password` to keep the current one, and `role` to keep the current role.

**200 OK:** updated employee response.
**Errors:** `400` invalid input or an admin demoting or deactivating themselves, `404` not found, `409` duplicate data.

## 8. Delete employee

`DELETE /api/employees/{id}`

Soft delete: the record stays in the database but is hidden.

**204 No Content**
**Errors:** `400` deleting yourself, `404` not found.

## 9. Get own profile

`GET /api/employees/me`

**200 OK:** employee response for the signed-in user.

## 10. Update own profile

`PUT /api/employees/me`

```json
{ "name": "Asha Sen", "mobileNumber": "9876543211", "password": "newpassword123" }
```

`name` and `mobileNumber` are required. `password` is optional.

**200 OK:** updated employee response.
**Errors:** `400` invalid input, `409` duplicate mobile number.

## 11. List colleagues

`GET /api/employees/colleagues?name=`

Returns people in your own department, including you, sorted by name. `name` is optional.

**200 OK**

```json
[
  {
    "id": 2,
    "name": "Asha Sen",
    "email": "asha@example.com",
    "mobileNumber": "9876543210",
    "designation": "Developer"
  }
]
```

---

## Errors

```json
{
  "title": "Not Found",
  "status": 404,
  "detail": "Employee not found with ID 99",
  "instance": "/api/employees/99"
}
```

| Code | Meaning |
|---|---|
| 400 | Invalid or missing input |
| 401 | Missing, invalid or expired token, or wrong login |
| 403 | Your role is not allowed |
| 404 | Employee not found |
| 409 | Duplicate or conflicting data |

`401` and `403` responses raised by the security filter have no JSON body.

**Note:** a duplicate mobile number is rejected by the unique index `uk_employee_mobile`, which must be created in the database. Its message is `Request conflicts with existing data` unless a specific check is added to the service.
