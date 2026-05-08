# StudyPlanner AI

An AI-powered study planning platform that turns your syllabus into a personalized, resource-rich study schedule.

## What it does

- Upload a PDF/DOCX syllabus or enter topics manually
- Pick your free time slots
- Generates an optimized study schedule (hard topics first, max 4 sessions/day)
- Each session includes an AI summary, YouTube video, article link, and flashcards
- Resources unlock only when the session time arrives
- Syncs your schedule to Google Calendar
- Persists all sessions to PostgreSQL

## Tech Stack

**Backend** — Spring Boot 3, PostgreSQL, JPA/Hibernate, Spring Security OAuth2, Apache PDFBox, Apache POI

**Frontend** — React 19, TypeScript, Tailwind CSS, Vite

**APIs** — YouTube Data API v3, Cohere (command-a-03-2025), Google Calendar API

---

## Setup

### Prerequisites

- Java 17+
- Node.js 18+
- PostgreSQL running locally
- API keys for: Google OAuth2, YouTube Data API v3, Cohere

### 1. Database

Create a PostgreSQL database:

```sql
CREATE DATABASE studyplanner;
```

### 2. Backend config

Copy the example config and fill in your values:

```bash
cp backend/backend/src/main/resources/application.properties.example \
   backend/backend/src/main/resources/application.properties
```

Edit `application.properties` with your:
- PostgreSQL credentials
- Google OAuth2 client ID and secret (from [Google Cloud Console](https://console.cloud.google.com))
- YouTube Data API v3 key
- Cohere API key

### 3. Google Cloud Console setup

1. Create a project at [console.cloud.google.com](https://console.cloud.google.com)
2. Enable **Google Calendar API** and **YouTube Data API v3**
3. Create OAuth2 credentials (Web application)
4. Add authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
5. Add test users under OAuth consent screen (while in Testing mode)

### 4. Run the backend

```bash
cd backend/backend
.\mvnw.cmd spring-boot:run       # Windows
./mvnw spring-boot:run           # Mac/Linux
```

Server starts on `http://localhost:8080`

### 5. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

App opens at `http://localhost:5173`

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/health` | Health check |
| POST | `/api/generate` | Generate plan from topics |
| POST | `/api/upload` | Generate plan from PDF/DOCX |
| POST | `/api/topics/extract` | Preview topics from file |
| GET | `/api/sessions` | Get all saved sessions |
| POST | `/api/sync` | Sync sessions to Google Calendar |
| GET | `/api/auth/status` | Check Google login status |

---

## Environment Variables / Secrets

All secrets live in `application.properties` which is gitignored. Never commit it.
Use `application.properties.example` as the template.

Key secrets:
- `spring.security.oauth2.client.registration.google.client-secret` — Google OAuth secret
- `youtube.api.key` — YouTube Data API v3 key
- `cohere.api.key` — Cohere API key
- `spring.datasource.password` — PostgreSQL password
