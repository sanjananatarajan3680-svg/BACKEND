# Document Access Control System – Backend (FSD-16)

## 1. Project overview
A REST backend where **users request access to documents** and **admins approve or reject** those requests.
The critical rule is enforced on the server, against the database, on every call:

> Only documents with **APPROVED** access can be downloaded by users. Any other download attempt returns **403**.

## 2. Tech stack
- Java 21, Spring Boot 3.5.7 (Web, Security, Validation)
- MongoDB Atlas (Spring Data MongoDB) – documents, file bytes, users and access requests all persist in the DB
- JWT (jjwt 0.12.6) + BCrypt password hashing
- Swagger UI (springdoc) at `/swagger-ui.html`
- Docker (for deployment)

## 3. User roles and permissions
| Action | USER | ADMIN |
|---|---|---|
| Register (public, always creates USER) | yes | – (admin is seeded from env vars) |
| Login | yes | yes |
| View document list with access status | yes | yes |
| Request access to a document | yes | no |
| Download a document | **only if APPROVED** | yes |
| Upload / edit / delete documents | no | yes |
| View all access requests, approve / reject | no | yes |

## 4. API endpoints
Send `Authorization: Bearer <token>` on everything except `/api/auth/register`, `/api/auth/login`, `/api/health`.

| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | `{name,email,password}` → token |
| POST | `/api/auth/login` | public | `{email,password}` → token, role |
| GET | `/api/auth/me` | any | current user |
| GET | `/api/health` | public | health check |
| GET | `/api/documents` | USER, ADMIN | list with `accessStatus` + `downloadable` |
| GET | `/api/documents/{id}` | USER, ADMIN | one document |
| POST | `/api/documents` | ADMIN | multipart: `file`, `title`, `description`, `category` |
| PUT | `/api/documents/{id}` | ADMIN | update metadata `{title,description,category}` |
| DELETE | `/api/documents/{id}` | ADMIN | delete doc + file + its requests |
| POST | `/api/documents/{id}/access-request` | USER | request access (409 if pending/approved; re-request allowed after rejection) |
| GET | `/api/documents/{id}/download` | USER (APPROVED only), ADMIN | file download, else 403 |
| GET | `/api/access-requests/my` | USER | my requests |
| GET | `/api/access-requests?status=PENDING` | ADMIN | all requests (status optional) |
| PUT | `/api/access-requests/{id}/approve` | ADMIN | approve a PENDING request |
| PUT | `/api/access-requests/{id}/reject` | ADMIN | reject a PENDING request |

`accessStatus` values for a USER: `NOT_REQUESTED`, `PENDING`, `APPROVED`, `REJECTED` (ADMIN sees `ADMIN`).
Errors are JSON: `{timestamp,status,error,message}` – 401 (no/invalid token), 403 (wrong role / not approved), 404, 409, 400.

## 5. Database collections (MongoDB)
- **users**: `_id, name, email (unique), passwordHash, role (USER|ADMIN), createdAt`
- **documents**: `_id, title, description, category, fileName, contentType, fileSize, uploadedById, uploadedByName, uploadedAt`
- **document_files**: `_id (= document id), data (bytes)` – file content is stored in the DB so it survives redeploys
- **access_requests**: `_id, userId, userName, userEmail, documentId, status (PENDING|APPROVED|REJECTED), requestedAt, decidedAt, decidedBy` – unique index on `(userId, documentId)`

## 6. Environment variables
See `.env.example`.

| Variable | Purpose |
|---|---|
| `MONGODB_URI` | Atlas connection string (include the DB name, e.g. `/document_access_db`) |
| `JWT_SECRET` | at least 32 characters |
| `JWT_EXPIRATION_MS` | token lifetime (default 86400000 = 24h) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_NAME` | admin account created on first start |
| `FRONTEND_URL` | allowed CORS origin(s), comma separated |
| `PORT` | set automatically by most hosts (default 8081) |

## 7. Run locally
1. Install JDK 21+ and Maven. Create a free MongoDB Atlas cluster, add a DB user, and allow your IP (Network Access).
2. Copy `.env.example` to `.env` and fill in real values (the app reads `.env` from the project root).
3. Run (from this folder; JDK 21 and Maven are required):
   ```
   mvn spring-boot:run
   ```
   (Or in PowerShell set the variables first: `$env:MONGODB_URI="..."; $env:JWT_SECRET="..."; ...`)
4. Open `http://localhost:8081/swagger-ui.html` – use **Authorize** with the token from `/api/auth/login`.

### Quick test (end to end)
```
# login as admin
curl -X POST localhost:8081/api/auth/login -H "Content-Type: application/json" -d '{"email":"admin@example.com","password":"ChangeMe@123"}'
# upload (ADMIN token)
curl -X POST localhost:8081/api/documents -H "Authorization: Bearer ADMIN_TOKEN" -F file=@sample.pdf -F title="Sample" -F category="General"
# register + login as a user, then request access
curl -X POST localhost:8081/api/documents/DOC_ID/access-request -H "Authorization: Bearer USER_TOKEN"
# download BEFORE approval -> 403
curl -i localhost:8081/api/documents/DOC_ID/download -H "Authorization: Bearer USER_TOKEN"
# admin approves
curl -X PUT localhost:8081/api/access-requests/REQUEST_ID/approve -H "Authorization: Bearer ADMIN_TOKEN"
# download AFTER approval -> 200 + file
curl -OJ localhost:8081/api/documents/DOC_ID/download -H "Authorization: Bearer USER_TOKEN"
```

## 8. Deploy (Render + MongoDB Atlas)
1. Push this folder to GitHub (the `.env` file is git-ignored).
2. Atlas → Network Access → allow `0.0.0.0/0` (Render IPs change).
3. Render → New → **Web Service** → connect the repo → Runtime **Docker**.
4. Add the environment variables from section 6 (`FRONTEND_URL` = your deployed frontend URL). Use a strong, unique `ADMIN_PASSWORD` and a random `JWT_SECRET` of at least 32 characters. Never use the sample password from `.env.example` in production.
5. Deploy. Health check path: `/api/health`.

## 9. Live links
- Frontend: _add link_
- Backend: _add link_  (Swagger: `<backend>/swagger-ui.html`)
