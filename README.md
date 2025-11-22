# LibraCore

LibraCore is a secure, production-style **Library & Asset Management Platform**  
built with **Java 21**, **Spring Boot 3**, and **MySQL 8**.

It exposes a REST API for authentication, catalog management, circulation workflows, fines,  
and simple reporting — with JWT security, Flyway migrations, a native C/JNI module for  
ISBN validation, and Dockerized deployment.

---

## Features

- **Authentication & Roles**
  - JWT-based auth with `ADMIN`, `STAFF`, and `MEMBER` roles
  - BCrypt password hashing
- **Catalog Management**
  - CRUD operations for books
  - Full-text-like search by title and author
  - Native C/JNI integration for fast ISBN-10/13 checksum validation
- **Circulation**
  - Issue and return loans with transactional updates
  - Overdue detection and scheduled processing
  - Fine calculation using a MySQL stored procedure
- **Database & Migrations**
  - MySQL 8 schema managed with Flyway
  - Indexes, triggers, and `compute_fine` stored procedure
- **Operations & DevOps**
  - Spring Boot 3, Maven build
  - Dockerfile + Docker Compose for local stack
  - GitHub Actions CI workflow
- **Testing**
  - JUnit 5 test skeleton
  - Testcontainers dependencies wired for MySQL integration tests

---

## Quick Start (Local)

### 1. Prerequisites

- Java 21 (Temurin / OpenJDK)
- Maven 3.x
- Docker & Docker Compose (optional but recommended)
- MySQL 8 (if not using Docker)

### 2. Start MySQL (via Docker)

From the repository root:

```bash
cd deploy/docker
docker-compose up -d db
```

This starts a MySQL 8 container with:

- database: `lmp`  
- user: `lmp`  
- password: `lmp`  

### 3. Run the backend

From the repository root:

```bash
cd backend
mvn clean package
mvn spring-boot:run
```

The API will be available at:

```text
http://localhost:8080
```

---

## Deploy to GitHub Pages (CI)

This project is a **backend API**, so it is not deployed directly to GitHub Pages.  
However, the repository includes a **GitHub Actions CI workflow** (`.github/workflows/ci.yml`) that:

- Checks out the repository
- Sets up Java 21 with Maven caching
- Runs `mvn verify` in the `backend/` module on each push and pull request

If you want to deploy a documentation site (for example, generated API docs or a static frontend),
you can:

1. Build the static site into a `docs/` or `gh-pages/` folder via a CI job.
2. Use an additional GitHub Actions workflow to deploy that folder to **GitHub Pages**.

The existing CI file is focused on **build and test**, which is typical for backend services.

---

## Repo Structure

High-level layout:

```text
LibraCore/
├─ backend/                     # Spring Boot backend (Maven project)
│  ├─ pom.xml
│  └─ src/
│     ├─ main/java/com/acme/lmp/
│     │  ├─ LmpApplication.java
│     │  ├─ config/            # Security config, JWT filter wiring
│     │  ├─ auth/              # Users, roles, JWT, login/register
│     │  ├─ catalog/           # Books, search, ISBN validation
│     │  ├─ circulation/       # Loans, members, fines, scheduler
│     │  ├─ common/            # Error handling, exceptions
│     │  └─ nativebridge/      # JNI bridge to C ISBN library
│     └─ main/resources/
│        ├─ application.yml
│        └─ db/migration/      # Flyway SQL migrations (V1, V2, ...)
├─ native/
│  └─ isbn/
│     └─ isbn.c                # C implementation for ISBN10/13 validation
├─ deploy/
│  └─ docker/
│     ├─ Dockerfile            # Multi-stage build for backend
│     └─ docker-compose.yml    # MySQL + backend services
├─ docs/
│  ├─ architecture.md          # High-level design
│  ├─ api.md                   # Endpoint summary
│  └─ db-schema.md             # DB tables overview
├─ scripts/
│  ├─ build.sh                 # Helper script to build backend
│  ├─ test.sh                  # Helper script to run tests
│  └─ docker-up.sh             # Helper script to start Docker stack
├─ .github/
│  └─ workflows/
│     └─ ci.yml                # GitHub Actions CI pipeline
├─ .editorconfig
├─ .gitignore
├─ .prettierrc.json
├─ .prettierignore
├─ README.md
├─ CONTRIBUTING.md
├─ CODE_OF_CONDUCT.md
├─ SECURITY.md
└─ LICENSE
```

---

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 3.x
- **Build Tool:** Maven
- **Database:** MySQL 8.x
- **Migrations:** Flyway
- **Security:** Spring Security, JWT (jjwt)
- **Native Interop:** C (JNI) for ISBN validation
- **Testing:** JUnit 5, Testcontainers (MySQL)
- **Containerization:** Docker, Docker Compose
- **CI:** GitHub Actions

---

## Development Notes

- **Configuration**
  - Database connection and JWT settings are in `backend/src/main/resources/application.yml`.
  - When running via Docker Compose, datasource properties are injected via environment variables.

- **Native Library**
  - `native/isbn/isbn.c` implements ISBN10/13 checksum validation and EAN-13 decode helper.
  - Build it into a shared library (e.g., `libisbn.so`, `isbn.dll`, `libisbn.dylib`) and ensure
    it is on `java.library.path` when running the backend in native-integrated mode.

- **Migrations**
  - Flyway migrations run automatically on application startup.
  - `V1__init.sql` defines base tables; `V2__indexes_triggers_procs.sql` adds indexes, trigger, and stored procedure.

- **Scheduling**
  - `OverdueScheduler` in the `circulation` module periodically marks overdue loans and computes fines.

---

## Contributing

Contributions are welcome! Basic guidelines:

1. **Fork** the repository and create a feature branch.
2. Run `mvn clean verify` inside `backend/` before opening a pull request.
3. Keep the style consistent with existing code (package structure, naming, formatting).
4. Update or add documentation in `docs/` when you introduce new modules or endpoints.

See [`CONTRIBUTING.md`](CONTRIBUTING.md) and [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) for more details.

---

## License

This project is licensed under the **MIT License**.  
See [`LICENSE`](LICENSE) for full text.
