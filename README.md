# Smart Farmer Assistance System

A production-ready full-stack web application that helps farmers report and solve agricultural problems using images and descriptions. Farmers can upload crop/soil images, describe issues (diseases, pests, soil, irrigation), and receive guidance from agriculture experts.

## Tech Stack

| Layer | Technology |
|-------|------------|
| **Frontend** | React 19, Vite, Axios, React Router |
| **Backend** | Java 17, Spring Boot 3.2 |
| **Database** | MySQL (H2 for dev) |
| **Auth** | JWT |
| **API Docs** | Swagger/OpenAPI |
| **Build** | Maven (backend), npm (frontend) |

## Project Structure

```
smart-farmer-assistance/
├── pom.xml                 # Backend Maven config
├── src/main/java/com/smartfarmer/assistance/
│   ├── SmartFarmerApplication.java
│   ├── config/             # Security, Web, OpenAPI
│   ├── controller/         # Auth, Issue, Admin
│   ├── domain/             # User, FarmerIssue, IssueImage, ExpertResponse
│   ├── dto/                # Request/Response DTOs
│   ├── exception/          # Global exception handler
│   ├── repository/         # JPA repositories
│   ├── security/           # JWT, UserDetails
│   └── service/            # Auth, Issue, FileStorage
├── src/main/resources/
│   ├── application.yml
│   └── application-dev.yml
├── frontend/               # React app
│   ├── src/
│   │   ├── api/            # Axios API client
│   │   ├── components/     # Login, Dashboard, IssueForm, AdminPanel, etc.
│   │   └── context/        # AuthContext
│   └── package.json
└── README.md
```

## Features

### Farmer
- Register & login
- Create issues (Crop Disease, Pest, Soil, Irrigation, Other)
- Upload multiple images per issue
- View submitted issues and expert responses
- Track status (OPEN, IN_PROGRESS, RESOLVED)

### Admin / Expert
- Login as admin
- View all issues with filters (category, status)
- Add solutions, advice, fertilizer suggestions
- Update issue status

## Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- MySQL 8 (or use H2 with dev profile)
- Maven 3.8+

### Backend

```bash
# From smart-farmer-assistance directory
cd d:\Backend\smart-farmer-assistance

# Run with MySQL (default)
mvn spring-boot:run

# Run with H2 + sample data (dev profile)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Sample users (dev profile only):**
| Role | Mobile | Password |
|------|--------|----------|
| Admin | 9999999999 | admin123 |
| Farmer | 9876543210 | farmer123 |
| Expert | 8888888888 | expert123 |

**MySQL setup:** Update `application.yml` with your MySQL credentials. Default: `root/root`, database `smart_farmer_db` (created automatically).

**API base:** `http://localhost:8080/api`  
**Swagger UI:** `http://localhost:8080/api/swagger-ui.html`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:3000`. The dev server proxies `/api` to the backend.

### Production Build

```bash
# Backend
mvn clean package
java -jar target/smart-farmer-assistance-1.0.0.jar

# Frontend
cd frontend && npm run build
# Serve the dist/ folder with nginx, etc.
```

## REST API Examples

### Auth
```bash
# Register
POST /api/auth/register
{"name":"John","mobile":"9876543210","password":"pass123","role":"FARMER"}

# Login
POST /api/auth/login
{"mobile":"9876543210","password":"pass123"}
# Response: { token, userId, name, mobile, role }
```

### Issues (requires JWT)
```bash
# Create issue (multipart/form-data)
POST /api/issues
Authorization: Bearer <token>
Form: title, description, category, images (files)

# Get my issues
GET /api/issues?page=0&size=10
```

### Admin (requires ADMIN/EXPERT role)
```bash
# List all issues
GET /api/admin/issues?category=CROP_DISEASE&status=OPEN

# Add response
POST /api/admin/issues/1/response
{"solutionText":"Apply neem oil spray..."}

# Update status
PATCH /api/admin/issues/1/status
{"status":"RESOLVED"}
```

## Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `spring.datasource.url` | jdbc:mysql://localhost:3306/smart_farmer_db | DB URL |
| `app.upload.dir` | ${user.home}/smart-farmer-uploads | Image storage path |
| `app.upload.max-file-size` | 5MB | Per-file limit |
| `jwt.secret` | (in app) | JWT signing key |
| `jwt.expiration-ms` | 86400000 | 24 hours |

## Resume-Ready Project Description

**Smart Farmer Assistance System** – Full-stack agricultural problem-reporting platform built with React and Spring Boot. Farmers upload crop images and descriptions; experts provide solutions and fertilizer advice. Implemented JWT auth, role-based access (Farmer/Admin/Expert), REST APIs with Swagger, file upload, pagination, and global exception handling. MySQL + JPA with clean layered architecture.
