# Database Schema

Main tables:

- `users(id, username, password_hash, role, active, created_at)`
- `members(id, full_name, email, phone, joined_at, active)`
- `books(id, isbn, title, author, category, copies_total, copies_available, created_at, version)`
- `loans(id, book_id, member_id, issue_date, due_date, return_date, status)`
- `fines(id, loan_id, amount, paid, created_at)`

Schema is managed by Flyway migrations under `backend/src/main/resources/db/migration`.
