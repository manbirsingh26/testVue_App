This is part of labs being done in class. Every lab adds a new feature to the application.
# testVue_App – Course Registration System

This project is built during the in-class labs, and each lab adds a new feature. It has two parts:

- **Frontend:** Vue 3 + Vite (`vue_demo_frontend`)
- **Backend:** Spring Boot + H2 in-memory database (`java_backend/crs`)

## Features

- Student login, registration and account removal
- Role-based login (Student / Faculty)
- Faculty dashboard to add new courses (`POST /api/courses`)
- Course list for students (`GET /api/courses`)
- Users are routed by role after login (role is saved in `localStorage`)

## Requirements

- Node.js and npm
- Java 21
- Eclipse / Spring Tool Suite (or Maven)

## How to Run

### 1. Backend

Open `java_backend/crs` in Eclipse, then right-click `CrsApplication.java` → **Run As → Spring Boot App**.

Or from CMD:

```cmd
cd java_backend\crs
mvnw.cmd spring-boot:run
```

The backend runs at `http://localhost:8080`.

### 2. Frontend

Install the packages (first time only, or after deleting `node_modules`):

```cmd
cd vue_demo_frontend
npm install
```

Start the development server:

```cmd
npm run dev
```

Open `http://localhost:5173` in the browser.

## Test Accounts

| Role    | User ID    | Password |
|---------|------------|----------|
| Student | `1001`     | `123456` |
| Faculty | `faculty1` | `123`    |

## API Endpoints

| Method | Endpoint        | Description                     |
|--------|-----------------|---------------------------------|
| POST   | `/api/login`    | Log in as Student or Faculty    |
| POST   | `/api/register` | Register a new student          |
| POST   | `/api/remove`   | Remove a student account        |
| GET    | `/api/courses`  | Get all courses                 |
| POST   | `/api/courses`  | Add a new course (Faculty)      |

## Notes

- H2 is an in-memory database, so courses added by faculty are lost when the backend restarts.
- `node_modules` is not included in the repository. Run `npm install` to recreate it.