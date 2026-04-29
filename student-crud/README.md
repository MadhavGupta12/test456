# Student CRUD — Spring Boot + JDBC + PostgreSQL

A production-ready Spring Boot application that performs CRUD operations on a `students` table using **JdbcTemplate** (no ORM/Hibernate).

---

## Project Structure

```
student-crud/
├── pom.xml
└── src/
    └── main/
        ├── java/com/example/studentcrud/
        │   ├── StudentCrudApplication.java       ← Entry point
        │   ├── controller/
        │   │   └── StudentController.java         ← REST endpoints
        │   ├── service/
        │   │   ├── StudentService.java            ← Business logic interface
        │   │   └── StudentServiceImpl.java        ← Business logic implementation
        │   ├── repository/
        │   │   ├── StudentRepository.java         ← Data access interface
        │   │   └── StudentRepositoryImpl.java     ← JdbcTemplate implementation
        │   ├── model/
        │   │   └── Student.java                   ← Entity class
        │   └── exception/
        │       ├── StudentNotFoundException.java  ← Custom 404 exception
        │       └── GlobalExceptionHandler.java   ← Centralized error handling
        └── resources/
            ├── application.properties             ← DB config
            └── schema.sql                         ← Table DDL + sample data
```

---

## Architecture

```
HTTP Request
    ↓
StudentController       (Presentation layer — REST API)
    ↓
StudentService          (Business layer — validation & logic)
    ↓
StudentRepository       (Data layer — JdbcTemplate SQL)
    ↓
PostgreSQL Database
```

---

## Prerequisites

| Tool        | Version    |
|-------------|------------|
| Java        | 17+        |
| Maven       | 3.8+       |
| PostgreSQL  | 13+        |

---

## Database Setup

1. Start PostgreSQL and create the database:

```sql
CREATE DATABASE student_db;
```

2. Connect and run the schema:

```bash
psql -U <your_user> -d student_db -f src/main/resources/schema.sql
```

This creates the `students` table and inserts 3 sample rows.

---

## Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/student_db
spring.datasource.username=your_db_username
spring.datasource.password=your_db_password
```

---

## Running the Application

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

---

## REST API Reference

### Create a Student
```
POST /students
Content-Type: application/json

{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "course": "Computer Science"
}
```
**Response:** `201 Created`
```json
{
  "id": 1,
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "course": "Computer Science"
}
```

---

### Get All Students
```
GET /students
```
**Response:** `200 OK`
```json
[
  { "id": 1, "name": "Alice Johnson", "email": "alice@example.com", "course": "Computer Science" },
  { "id": 2, "name": "Bob Smith",     "email": "bob@example.com",   "course": "Mathematics" }
]
```

---

### Get Student by ID
```
GET /students/1
```
**Response:** `200 OK` or `404 Not Found`

---

### Update a Student
```
PUT /students/1
Content-Type: application/json

{
  "name": "Alice M. Johnson",
  "email": "alice.m@example.com",
  "course": "Data Science"
}
```
**Response:** `200 OK`

---

### Delete a Student
```
DELETE /students/1
```
**Response:** `204 No Content`

---

## Error Responses

All errors return a consistent JSON body:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id: 99"
}
```

| Status | Cause                          |
|--------|--------------------------------|
| 400    | Blank/missing required fields  |
| 404    | Student ID not found           |
| 409    | Duplicate email address        |
| 500    | Unexpected server error        |

---

## Running Tests

```bash
mvn test
```

Tests are located in `src/test/java/` and use **Mockito** for mocking the repository layer.

---

## Sample cURL Commands

```bash
# Create
curl -X POST http://localhost:8080/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","course":"CS"}'

# Get all
curl http://localhost:8080/students

# Get by ID
curl http://localhost:8080/students/1

# Update
curl -X PUT http://localhost:8080/students/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Updated","email":"alice@example.com","course":"Data Science"}'

# Delete
curl -X DELETE http://localhost:8080/students/1
```
