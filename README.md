# Document Access Control System – Backend (FSD-16)

## 1. Project overview
A REST backend where users request access to documents and admins approve or reject those requests.

Only documents with APPROVED access can be downloaded by users. Other download attempts return 403.

## 2. Tech stack
- Java 21, Spring Boot 3.5.7
- MongoDB Atlas
- JWT authentication and BCrypt password hashing
- Swagger UI
- Docker

## 3. User roles and permissions

| Action | USER | ADMIN |
|---|---|---|
| Register | Yes | No |
| Login | Yes | Yes |
| View documents | Yes | Yes |
| Request access | Yes | No |
| Download approved documents | Yes | Yes |
| Upload/edit/delete documents | No | Yes |
| Approve/reject requests | No | Yes |

## 4. API endpoints

**Live Swagger Documentation:**  
[Open Swagger UI – Explore and Test API Endpoints](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html)

| Method | Path | Swagger Documentation |
|---|---|---|
| POST | `/api/auth/register` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| POST | `/api/auth/login` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| GET | `/api/auth/me` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| GET | `/api/health` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| GET | `/api/documents` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| GET | `/api/documents/{id}` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| POST | `/api/documents` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| PUT | `/api/documents/{id}` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| DELETE | `/api/documents/{id}` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| POST | `/api/documents/{id}/access-request` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| GET | `/api/documents/{id}/download` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| GET | `/api/access-requests/my` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| GET | `/api/access-requests` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| PUT | `/api/access-requests/{id}/approve` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |
| PUT | `/api/access-requests/{id}/reject` | [View APIs](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html) |

Protected endpoints require:

`Authorization: Bearer <token>`

## 5. Database collections
- users
- documents
- document_files
- access_requests

## 6. Environment variables

See `.env.example`.

Required configuration includes:
- `MONGODB_URI`
- `JWT_SECRET`
- `JWT_EXPIRATION_MS`
- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`
- `ADMIN_NAME`
- `FRONTEND_URL`
- `PORT`

Never commit your actual `.env` file or credentials.

## 7. Run locally

1. Install JDK 21 and Maven.
2. Configure your `.env` file using `.env.example`.
3. Run:

```bash
mvn spring-boot:run
```

4. Open Swagger:

`http://localhost:8081/swagger-ui/index.html`

## 8. Deployment

The backend can be deployed using Docker and MongoDB Atlas.

Configure the required environment variables in your hosting provider. Keep credentials private and use a strong JWT secret.

Health check:

`/api/health`

## 9. Live links

- **Frontend:** [Open Document Access Control System](https://document-access-frontend.vercel.app/)
- **Backend:** [Backend – Render](https://document-access-control-system-backend-p9zy.onrender.com/)
- **Swagger:** [Open Live API Documentation](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html)
- **Backend GitHub:** [BACKEND Repository](https://github.com/sanjananatarajan3680-svg/BACKEND)
- **Frontend GitHub:** [FRONTEND Repository](https://github.com/sanjananatarajan3680-svg/FRONTEND)