# Transaction Management - Case Study
 
Batch import + REST API + React frontend for the assessment dataset (`dataSource.txt`).
Java 17 + Spring Boot 3 backend, PostgreSQL, JWT auth, optimistic locking for
concurrent edits, React (Vite) frontend with plain hooks.
 
```
MaybankAsstment/
├── database/        schema.sql (PostgreSQL)
├── backend/          Spring Boot REST API + batch importer
├── frontend/         React (Vite) UI
└── docs/             Class diagram + activity diagrams (Mermaid)
```
 
---
 
## 1. Prerequisites
 
- **Java 17** (`java -version`)
- **Maven 3.9+** (`mvn -version`)
- **Node.js 18+** and npm (`node -v`)
- **PostgreSQL** running locally, with a database created for this app
## 2. Database setup (PostgreSQL)
 
```bash
createdb maybank_assessment
 
# run the schema yourself - it sets up the indexes too
psql -d maybank_assessment -f database/schema.sql
```
 
Or skip schema.sql entirely and let Hibernate create the table on first run
(`spring.jpa.hibernate.ddl-auto: update` is already the default in
application.yml) - just `createdb` and you're good.
 
Update `backend/src/main/resources/application.yml` if your Postgres
username/password/port aren't the defaults (`postgres` / `postgres` / `5432`):
 
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/maybank_assessment
    username: postgres
    password: postgres
```
 
## 3. Run the backend
 
```bash
cd backend
mvn clean install
mvn spring-boot:run
```
 
Runs on **http://localhost:8080**.
 
Swagger UI: **http://localhost:8080/swagger-ui.html**
 
### Default login
 
| Field | Value |
|---|---|
| Username | `admin` |
| Password | `admin123` |
 
(BCrypt hash lives in `application.yml` under `app.security.admin-*` - change
it before sharing this with anyone else.)
 
## 4. Run the batch import
 
Dataset (`dataSource.txt`) is bundled at
`backend/src/main/resources/dataSource.txt`.
 
```bash
# 1. log in to get a token
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
 
# copy the "token" value from the response, then:
 
# 2. trigger the import
curl -X POST http://localhost:8080/api/v1/batch/import \
  -H "Authorization: Bearer <PASTE_TOKEN_HERE>"
```
 
Returns a summary: rows read / inserted / skipped, with reasons for any
skipped rows. Safe to re-run - each run truncates and reloads the table.
 
> Alternative: set `app.batch.auto-run-on-startup: true` in `application.yml`
> to have it run automatically on startup instead (via `StartupBatchRunner`).
 
## 5. Run the frontend
 
```bash
cd frontend
npm install
npm run dev
```
 
Opens on **http://localhost:5173**. Vite proxies `/api/*` to port 8080, so
there's no CORS config needed.
 
Log in with `admin` / `admin123`, same as above.
 
---
 
## 6. Sample API requests
 
```bash
# List, paginated
curl http://localhost:8080/api/v1/transactions?page=0&size=10&sort=trxDate,desc \
  -H "Authorization: Bearer <TOKEN>"
 
# Search (any combination of filters - all optional)
curl "http://localhost:8080/api/v1/transactions/search?customerId=222&description=FUND" \
  -H "Authorization: Bearer <TOKEN>"
 
# Get one (note the "version" field - you need it for PUT)
curl http://localhost:8080/api/v1/transactions/1 \
  -H "Authorization: Bearer <TOKEN>"
 
# Update description (must echo back the version from the GET above)
curl -X PUT http://localhost:8080/api/v1/transactions/1 \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"description":"UPDATED DESCRIPTION","version":0}'
```
 
## 7. Running the tests
 
```bash
cd backend
mvn test
```
 
Covers:
- `PipeDelimitedTransactionParserTest` - well-formed row, malformed row,
  header/blank-line skipping
- `TransactionServiceImplTest` - mocked repository, including the
  optimistic-lock-to-409 mapping
- `TransactionConcurrencyIT` - real `@SpringBootTest` + `MockMvc` against H2
  that proves the 409 actually happens on a stale version
---
 
## 8. Demo script (concurrency / debugging walkthrough)
 
1. Open two browser tabs, log in as `admin` in both.
2. In both tabs, open the same transaction (note both show the same
   `version`, e.g. `0`).
3. Save in **Tab 1** -> succeeds, version becomes `1`.
4. Save in **Tab 2** (still holding the stale `version=0`) -> modal shows
   *"This record was modified by another user..."* instead of a generic error.
5. In the IDE: breakpoint on `GlobalExceptionHandler.handleConflict`, repeat
   step 4, step through - `saveAndFlush` throws
   `OptimisticLockingFailureException`, caught and mapped to a 409.