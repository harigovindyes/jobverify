# Job Applicant Profile Verification System

The project has a React/TypeScript frontend and a Java 17 Spring Boot backend. The backend stores application data in MongoDB.

## Prerequisites

- Java 17 and Maven
- Node.js and npm
- A running MongoDB server (local or hosted)

## Configure MongoDB

By default, the backend connects to:

```text
mongodb://localhost:27017/jobverify_db
```

Set `MONGODB_URI` if you use a different MongoDB server. For example, in PowerShell:

```powershell
$env:MONGODB_URI = "mongodb://localhost:27017/jobverify_db"
$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

For MongoDB Atlas, use the connection URI supplied by Atlas and keep credentials out of source control.
Set a private `JWT_SECRET` of at least 32 characters for the backend. Generate a new value for each environment and do not commit it.

## Run the application

Start the backend in one terminal:

```powershell
cd backend
mvn spring-boot:run
```

Start the frontend in another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open the frontend URL shown by Vite, normally `http://localhost:5173`. The frontend proxies API requests to the backend at `http://localhost:8080`.
