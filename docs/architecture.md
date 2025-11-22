# Architecture

LibraCore is a layered Spring Boot backend consisting of the following modules:

- **auth**: user management, JWT authentication, role-based access
- **catalog**: books and asset catalog, JNI-based ISBN validation
- **circulation**: loans, members, fines, overdue scheduler
- **nativebridge**: Java/JNI bridge to the native C ISBN library
- **common**: shared exceptions and error handling

The system uses MySQL 8 with Flyway migrations, is packaged with Maven,
and can be run locally or via Docker Compose.
