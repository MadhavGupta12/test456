# Student CRUD - Spring Boot + JDBC + PostgreSQL

A simple Student Management app with:

- Spring Boot REST API
- JdbcTemplate data access
- PostgreSQL database
- Static HTML/CSS/JavaScript frontend
- Service-layer unit tests

## Project Structure

```text
student-crud/
├── pom.xml
├── src/main/java/com/example/studentcrud/
│   ├── StudentCrudApplication.java
│   ├── controller/StudentController.java
│   ├── exception/GlobalExceptionHandler.java
│   ├── exception/StudentNotFoundException.java
│   ├── model/Student.java
│   ├── repository/StudentRepository.java
│   ├── repository/StudentRepositoryImpl.java
│   ├── service/StudentService.java
│   └── service/StudentServiceImpl.java
├── src/main/resources/
│   ├── application.properties
│   ├── schema.sql
│   └── static/
│       ├── index.html
│       ├── app.js
│       └── styles.css
└── src/test/java/com/example/studentcrud/service/StudentServiceImplTest.java
```

## Requirements

- Java 17+
- Maven 3.8+
- PostgreSQL 13+

## Local Database Setup

Open PostgreSQL and create the database:

```sql
CREATE DATABASE student_db;
```

The app runs `src/main/resources/schema.sql` automatically on startup. It creates the `students` table and inserts sample data only when those emails do not already exist.

Default local database settings are:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/student_db
spring.datasource.username=postgres
spring.datasource.password=root
```

You can override them without editing the file:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/student_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_password"
```

## Run

```bash
mvn spring-boot:run
```

Open:

```text
http://localhost:8080
```

## Test

```bash
mvn test
```

## API

```http
GET /students
GET /students/{id}
POST /students
PUT /students/{id}
DELETE /students/{id}
```

Example create request:

```bash
curl -X POST http://localhost:8080/students \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Alice\",\"email\":\"alice.new@example.com\",\"course\":\"Computer Science\"}"
```
