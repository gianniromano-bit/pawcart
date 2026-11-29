# PawCart

Pet supply e-commerce platform (CPAN-228 group project). Customers browse and order pet products; staff manage the catalog and stock across distribution centres.

## Team
- Gianni Romano: entities, repositories, seed data, Add Item form and validation
- Ikechukwu Ike: layout, home and info pages, list view (filter, sort, pagination), styling

## Stack
Spring Boot 3, Thymeleaf, Spring Data JPA, Spring Security, Spring Data REST (under `/api`), H2, Bootstrap 5.

## Run
```
./mvnw spring-boot:run
```
Open http://localhost:8080. Add an item at http://localhost:8080/items/new. H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/pawcart`).

Sample data is loaded from `data.sql` on every start.

## Security (Deliverable 2)
- Registration at `/register` (always creates a CUSTOMER), passwords encoded with BCrypt
- `Customer` implements `UserDetails`; roles: ADMIN, STAFF, CUSTOMER
- Public: home, login, register, browsing items. STAFF and ADMIN can add and edit items. ADMIN only: delete, `/admin/**`, `/api/**`, H2 console
- Edit: `/items/{id}/edit` (ADMIN, STAFF). Delete: POST `/items/{id}/delete` (ADMIN). Deleting an item also removes its stock rows
- Admin area: `/admin` (dashboard) and `/admin/items` (table with Edit and Delete), ADMIN only
- Logged-in user and Log in / Log out live in the navbar (`fragments/userbar.html`)
- Users are recreated on every start (`ddl-auto=create`), so accounts registered earlier are gone after a restart

Demo accounts (created at startup):

| Username | Password | Role |
|---|---|---|
| admin | Admin123! | ADMIN |
| staff | Staff123! | STAFF |
| customer | Customer123! | CUSTOMER |
