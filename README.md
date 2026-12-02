# Library Management System

A Spring Boot web application for managing a library's books, students, and book-issuing operations. It has a Thymeleaf web interface protected by form-based login, plus a REST API, all backed by MySQL.

---

## Features

- Manage books and students (create, view, edit, delete, search)
- Issue a book to a student with a due date, and record its return
- Track whether each book is available, and each issue's status (`ISSUED`, `RETURNED`, `OVERDUE`)
- View all issues, active issues, returned books, and a single student's issue history
- Home dashboard showing totals for books, students, active issues and returned books
- User registration, login and logout (Spring Security, BCrypt-hashed passwords)
- REST API under `/api/v1`
- Validation on all input, with a global handler that returns field errors as JSON

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.0.6 |
| Web | Spring MVC |
| View layer | Thymeleaf |
| Security | Spring Security (form login) |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL 8+ (H2 on the classpath) |
| Object mapping | MapStruct 1.6.3 |
| Boilerplate reduction | Lombok |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Mockito, Spring MockMvc |
| Build | Maven (wrapper included) |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/thokozanimahlangu/
│   │   ├── bootstrap/       # BootStrapData: seeds sample books and students
│   │   ├── controllers/     # REST controllers: Book, Student, IssueBook
│   │   ├── web/             # Thymeleaf controllers: Home, Authentication, Book, Student, IssueBook
│   │   ├── security/        # SecurityConfig
│   │   ├── entities/        # Book, Student, IssueBook, User
│   │   ├── models/          # DTOs and the IssueStatus enum
│   │   ├── mappers/         # MapStruct: Book, Student, IssueBook
│   │   ├── repositories/    # Spring Data repositories + JPA Specifications
│   │   ├── services/        # Service interfaces + JPA implementations, CustomUserDetailsService
│   │   └── exceptions/      # NotFoundException, BookAlreadyIssued/Returned, CustomErrorController
│   └── resources/
│       ├── application.properties
│       ├── application-local.properties
│       ├── application-prod.properties
│       └── templates/       # books/, students/, issues/, fragments/, index, login, register
└── test/
    └── java/com/thokozanimahlangu/
        ├── bootstrap/       # BootStrapDataTest
        └── controllers/     # BookControllerTest, StudentControllerTest (slice)
                             # BookControllerIT, StudentControllerIT (integration)
```

---

## Domain Model

### Book
| Field | Type | Notes |
|---|---|---|
| id | UUID | Primary key, auto-generated |
| title | String | Required, max 100 chars |
| author | String | Required, max 250 chars |
| isbn | String | Required, max 17 chars |
| publicationYear | Integer | Required |
| available | boolean | Defaults to `true`; set to `false` while issued |
| createdDate / updateDate | LocalDateTime | Set automatically |

### Student
| Field | Type | Notes |
|---|---|---|
| id | UUID | Primary key, auto-generated |
| firstName | String | Required, max 100 chars |
| lastName | String | Required, max 100 chars |
| email | String | Required, max 100 chars, unique in the database |
| createdDate / updateDate | LocalDateTime | Set automatically |

### IssueBook
Links one `Student` to one `Book` (many-to-one on both sides).

| Field | Type | Notes |
|---|---|---|
| id | UUID | Primary key, auto-generated |
| student / book | relation | Who borrowed what |
| issueDate | LocalDateTime | Set automatically |
| dueDate | LocalDate | Required in the issue request |
| returnDate | LocalDate | Set when the book is returned |
| status | `IssueStatus` | `ISSUED`, `RETURNED` or `OVERDUE` |

### User
Application login account (table `users`): `id`, unique `username`, BCrypt-hashed `password`, `enabled`.

---

## Web Pages

All pages require login except `/login`, `/register` and `/css/**`.

| Path | Description |
|---|---|
| `/` | Dashboard with totals |
| `/login`, `/register`, `/logout` | Authentication |
| `/books` | List and search; also `/books/create`, `/books/{id}`, `/books/edit/{id}` |
| `/students` | List and search; also `/students/create`, `/students/{id}`, `/students/edit/{id}` |
| `/issues` | All issues; also `/issues/active`, `/issues/returned`, `/issues/create`, `/issues/{id}` |

---

## REST API

Base path: `/api/v1`. Requests must be authenticated.

### Books: `/api/v1/books`

| Method | Endpoint | Description | Response |
|---|---|---|---|
| `GET` | `/api/v1/books` | List books (filterable) | `200` |
| `GET` | `/api/v1/books/{bookId}` | Get one book | `200` / `404` |
| `POST` | `/api/v1/books` | Create a book | `201` + `Location` |
| `PUT` | `/api/v1/books/{bookId}` | Full update | `204` / `404` |
| `PATCH` | `/api/v1/books/{bookId}` | Partial update | `204` |
| `DELETE` | `/api/v1/books/{bookId}` | Delete | `204` / `404` |

Filters: `id`, `title`, `author`, `publicationYear`, `isbn`, `available`

### Students: `/api/v1/students`

| Method | Endpoint | Description | Response |
|---|---|---|---|
| `GET` | `/api/v1/students` | List students (filterable) | `200` |
| `GET` | `/api/v1/students/{studentId}` | Get one student | `200` / `404` |
| `POST` | `/api/v1/students` | Create a student | `201` + `Location` |
| `PUT` | `/api/v1/students/{studentId}` | Full update | `204` / `404` |
| `PATCH` | `/api/v1/students/{studentId}` | Partial update | `204` / `404` |
| `DELETE` | `/api/v1/students/{studentId}` | Delete | `204` / `404` |

Filters: `studentId`, `firstName`, `lastName`, `email`

### Issues: `/api/v1/issues`

| Method | Endpoint | Description | Response |
|---|---|---|---|
| `POST` | `/api/v1/issues` | Issue a book (`studentId`, `bookId`, `dueDate`) | `201` + `Location` |
| `PATCH` | `/api/v1/issues/{issueId}/return` | Return a book | `204` / `404` |
| `GET` | `/api/v1/issues` | List all issues | `200` |
| `GET` | `/api/v1/issues/{issueId}` | Get one issue | `200` / `404` |
| `GET` | `/api/v1/issues/active` | Issues not yet returned | `200` |
| `GET` | `/api/v1/issues/returned` | Returned issues | `200` |
| `GET` | `/api/v1/students/{studentId}/issues` | A student's full history | `200` / `404` |
| `GET` | `/api/v1/students/{studentId}/issues/active` | A student's active issues | `200` / `404` |

Issuing a book that is already out is rejected with `BookAlreadyIssuedException`.

---

## Configuration

Spring profiles select the database connection. The `local` profile is active by default.

| Profile | File | Connection |
|---|---|---|
| `local` (default) | `application-local.properties` | MySQL at `localhost:3306/lmsdb`, user `root` / password `root` |
| `prod` | `application-prod.properties` | Taken from environment variables |

Edit the username and password in `application-local.properties` to match your own MySQL setup.

To run with the `prod` profile, set these environment variables and activate the profile:

```
MYSQL_URL        # JDBC URL without the "jdbc:" prefix, e.g. mysql://host:3306/dbname
MYSQLUSER
MYSQLPASSWORD
```

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

Hibernate runs with `spring.jpa.hibernate.ddl-auto=update`, so missing tables and columns are created on startup.

---

## Getting Started

### Prerequisites

- Java 25+
- Maven 3.9+ (or the included `./mvnw`)
- MySQL 8+

### Run the application

```bash
git clone git@github.com:johnmahlangu/Library-Management-System-SpringBoot.git
cd Library-Management-System

# Create the database (see below), then:
./mvnw spring-boot:run
```

Open `http://localhost:8080`, register an account at `/register`, then log in.

### Database setup

`SetUpSQL.sql` creates the `LMSdb` database and the `Book`, `Student` and `IssueBook` tables.

```bash
mysql -u root -p < SetUpSQL.sql
```

---

## Running Tests

```bash
./mvnw test
```

- `BookControllerTest`, `StudentControllerTest`: MockMvc slice tests with a mocked service layer. No database needed.
- `BookControllerIT`, `StudentControllerIT`: full `@SpringBootTest` integration tests using the configured datasource.
- `BootStrapDataTest`: checks the seed data loads.

---

## Roadmap

- [x] JPA entities, repositories and JPA Specifications
- [x] Service layer, REST controllers and MapStruct mappers
- [x] Issue and return books
- [x] Authentication (register, login, logout)
- [x] Thymeleaf pages for books, students and issues
- [x] Book and student controller tests (slice and integration)
- [ ] Tests for the issue controller, services and security
- [ ] CSS styling
- [ ] Automatic `OVERDUE` status

---

## Author

Thokozani Mahlangu
