# Document Access Control System – Backend

A secure REST API backend for a full-stack **Document Access Control System**, developed using Java, Spring Boot, MongoDB, and JWT-based authentication.

The application allows users to register, log in, view documents, request document access, and download documents after approval. Administrators manage documents and approve or reject access requests using role-based access control.

## Project Links

- **Live Backend API (Render):** https://document-access-control-system-backend-p9zy.onrender.com/
- **Live Frontend (Vercel):** https://document-access-frontend.vercel.app/
- **Backend Repository:** https://github.com/sanjananatarajan3680-svg/BACKEND
- **Frontend Repository:** https://github.com/sanjananatarajan3680-svg/FRONTEND
- **Live Swagger API Documentation:** https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html

## 1. Technologies Used

- Java 21
- Spring Boot 3.5.7
- Spring Web
- Spring Security
- Spring Data MongoDB
- MongoDB Atlas
- JWT Authentication
- BCrypt Password Encryption
- Maven
- Springdoc OpenAPI / Swagger UI
- Docker
- Render (Backend Deployment)

## 2. Features

### Authentication and Authorization
- User registration and login.
- JWT-based stateless authentication.
- Secure password hashing using BCrypt.
- Role-based access control with USER and ADMIN roles.
- Protected REST API endpoints.
- Admin account initialization through environment configuration.

### Document Management
- View available documents.
- Retrieve individual document details.
- Admin can upload new documents.
- Admin can update document information.
- Admin can delete documents.
- Document metadata and file information are managed separately.

### Document Access Management
- Users can request access to documents.
- Users can view their own access requests.
- Admin can view submitted access requests.
- Admin can approve or reject access requests.
- Users can download documents only after their access is approved.

### Security
- JWT validation for protected endpoints.
- Admin-only access to administrative operations.
- Role-based authorization.
- Access-request validation.
- Download authorization checks.
- CORS configuration for frontend communication.
- Unauthorized and forbidden requests are handled using HTTP status codes.

## 3. Application Architecture

The backend follows a layered Spring Boot architecture:

- **Controller Layer:** Handles incoming REST API requests.
- **Service Layer:** Contains business logic, document management, and access-control operations.
- **Repository Layer:** Communicates with MongoDB.
- **Model Layer:** Defines application entities and data structures.
- **DTO Layer:** Handles request and response data.
- **Security Layer:** Manages JWT authentication and role-based authorization.
- **Configuration Layer:** Contains application security and API documentation configurations.

## 4. User Roles and Permissions

### USER
- Register and log in.
- View available documents.
- Retrieve individual document details.
- Request access to documents.
- View personal access requests.
- Download documents after access approval.
- View personal account information.

### ADMIN
- Log in to the admin account.
- View documents.
- Upload new documents.
- Update document information.
- Delete documents.
- View all access requests.
- Approve document access requests.
- Reject document access requests.
- Download documents.

Only administrators can perform administrative document-management and access-approval operations.

## 5. REST API Endpoints

All protected endpoints require JWT authentication.

### Authentication

| Method | Endpoint | Permission | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new user |
| POST | `/api/auth/login` | Public | Authenticate and receive JWT |
| GET | `/api/auth/me` | Authenticated | Retrieve current user information |

### Health Check

| Method | Endpoint | Permission | Purpose |
|---|---|---|---|
| GET | `/api/health` | Public | Check backend health |

### Document Management

| Method | Endpoint | Permission | Purpose |
|---|---|---|---|
| GET | `/api/documents` | Authenticated | Get available documents |
| GET | `/api/documents/{id}` | Authenticated | Retrieve document details |
| POST | `/api/documents` | ADMIN | Upload a document |
| PUT | `/api/documents/{id}` | ADMIN | Update document information |
| DELETE | `/api/documents/{id}` | ADMIN | Delete a document |
| GET | `/api/documents/{id}/download` | Authenticated, subject to access approval | Download a document |

### Document Access Requests

| Method | Endpoint | Permission | Purpose |
|---|---|---|---|
| POST | `/api/documents/{id}/access-request` | USER | Request access to a document |
| GET | `/api/access-requests/my` | USER | View personal access requests |
| GET | `/api/access-requests` | ADMIN | View all access requests |
| PUT | `/api/access-requests/{id}/approve` | ADMIN | Approve an access request |
| PUT | `/api/access-requests/{id}/reject` | ADMIN | Reject an access request |

### API Documentation

For interactive API testing, use the live Swagger documentation:

**[Open Swagger UI – Explore and Test API Endpoints](https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html)**

## 6. Database

The application uses MongoDB for persistent storage.

Main collections include:

- `users` – Stores registered user information, credentials, and roles.
- `documents` – Stores document metadata and information.
- `document_files` – Stores document file information.
- `access_requests` – Stores document access requests and their approval status.

MongoDB Atlas is used for cloud database hosting.

## 7. Document Access Validation and Security

The backend validates document access before allowing downloads.

- Checks whether the requested document exists.
- Checks the authenticated user's identity and role.
- Allows administrators to perform administrative operations.
- Allows users to submit document access requests.
- Allows administrators to approve or reject access requests.
- Verifies approval status before allowing a user to download a document.
- Prevents users from downloading documents without approved access.
- Returns HTTP 403 Forbidden when a user attempts an unauthorized download.
- Protects restricted API endpoints using JWT authentication.

**Important:** Only documents with an `APPROVED` access status can be downloaded by normal users.

## 8. Authentication Flow

1. Register an account using `POST /api/auth/register`.
2. Log in using `POST /api/auth/login`.
3. Receive a JWT token after successful authentication.
4. Include the token in protected API requests.
5. The backend validates the token and identifies the authenticated user.
6. Role-based authorization determines which operations the user can perform.

Authorization header:

`Authorization: Bearer <your-jwt-token>`

The backend validates the JWT before processing protected requests.

## 9. API Documentation – Swagger

The project includes Swagger UI through Springdoc OpenAPI.

**Local Swagger UI:**

http://localhost:8081/swagger-ui/index.html

**Live Swagger UI:**

https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html

Swagger supports interactive API testing and JWT bearer-token authorization through the **Authorize** option.

Users can explore available endpoints, view request and response formats, and test authenticated API operations.

## 10. Run Locally

### Prerequisites

- Java JDK 21
- Apache Maven
- MongoDB or MongoDB Atlas
- Git

### Step 1: Clone the repository

```bash
git clone https://github.com/sanjananatarajan3680-svg/BACKEND.git
```

### Step 2: Open the project directory

```bash
cd BACKEND
```

### Step 3: Configure environment variables

Create a local `.env` file using `.env.example` as a reference.

Required configuration includes:

- `MONGODB_URI` – MongoDB connection string.
- `JWT_SECRET` – Secret key used for JWT signing.
- `JWT_EXPIRATION_MS` – JWT expiration duration.
- `ADMIN_EMAIL` – Initial administrator email.
- `ADMIN_PASSWORD` – Initial administrator password.
- `ADMIN_NAME` – Administrator name.
- `FRONTEND_URL` – Frontend application URL.
- `PORT` – Backend server port.

Never commit your actual `.env` file, database credentials, or JWT secrets to GitHub.

### Step 4: Run the application

```bash
mvn spring-boot:run
```

The backend runs locally on:

http://localhost:8081

### Step 5: Open Swagger

http://localhost:8081/swagger-ui/index.html

## 11. Deployment

The backend is deployed using Render with Docker.

**Production API URL:**

https://document-access-control-system-backend-p9zy.onrender.com/

**Production Swagger URL:**

https://document-access-control-system-backend-p9zy.onrender.com/swagger-ui/index.html

The frontend communicates with the backend through REST API requests.

MongoDB Atlas is used for cloud database connectivity. Required environment variables, including database and JWT configuration, are maintained in the deployment environment.

## 12. Testing

The backend API can be tested using Swagger UI.

Testing includes:

- User registration and login.
- JWT authentication.
- Authenticated user profile access.
- Document retrieval.
- Document upload and management by ADMIN.
- Document access-request submission.
- Access-request approval and rejection.
- Download authorization based on access approval.
- Role-based authorization for USER and ADMIN.

Protected endpoints can be tested using the JWT token obtained after login through Swagger's **Authorize** option.

## 13. Future Enhancements

- Email notifications for access-request approvals and rejections.
- Document preview functionality.
- Advanced document search and filtering.
- Document access history and audit logs.
- Improved administrative analytics.
- Additional automated integration tests.

---

**Project:** Document Access Control System  
**Backend:** Spring Boot REST API  
**Database:** MongoDB Atlas  
**Authentication:** JWT  
**Authorization:** Role-Based Access Control  
**Deployment:** Render (Docker)