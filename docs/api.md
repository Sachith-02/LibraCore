# API Overview

## Auth

- `POST /api/auth/login` – login with username/password, returns JWT.
- `POST /api/auth/register` – create a new user (ADMIN only).

## Catalog

- `GET /api/books?query=&page=&size=` – search books.
- `POST /api/books` – create a new book (STAFF/ADMIN), validates ISBN via JNI.

## Circulation

- `POST /api/loans` – issue a loan for a book and member.
- `POST /api/loans/{id}/return` – return a loan, compute fine if overdue.
- `GET /api/loans/member/{memberId}` – list loans for a member.
