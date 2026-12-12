# Backend deployment checklist

## Before deployment
- Create a MongoDB Atlas database and database user.
- Set Atlas Network Access to allow the deployment host to connect.
- Keep the MongoDB URI, JWT secret, and admin password out of GitHub.
- Use a random `JWT_SECRET` with at least 32 characters.
- Choose a strong `ADMIN_PASSWORD`; do not use the example value.

## Render (Docker)
- Create a Web Service from this backend repository/folder.
- Select Docker as the runtime.
- Set these environment variables in the hosting dashboard:
  - `MONGODB_URI`
  - `JWT_SECRET`
  - `ADMIN_EMAIL`
  - `ADMIN_PASSWORD`
  - `ADMIN_NAME` (optional)
  - `FRONTEND_URL` (your frontend origin; comma-separated if there are multiple)
- The service reads the host-provided `PORT` automatically.
- Set health check path to `/api/health`.
- After deployment, test `https://YOUR-BACKEND/api/health` and
  `https://YOUR-BACKEND/swagger-ui.html`.

## Important
- A successful deployment still needs a real MongoDB connection.
- Add your deployed frontend URL to `FRONTEND_URL`; otherwise browser requests
  from the frontend may be blocked by CORS.
- Admin credentials are created from environment variables when the service
  first starts and the admin email is not already present in the database.
