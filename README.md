# APA Practical Assessment

Spring Boot (Java 21) backend + Vue 3 (Vite) frontend scaffold.

## Prerequisites
- JDK 21, Maven 3.9+
- Node 20+ / npm
- Docker (for MySQL)

## Run

Database (MySQL 8 in Docker, published on localhost:3307 so it doesn't clash with a local MySQL on 3306; point the app at it with `DB_URL=jdbc:mysql://localhost:3307/urlshortener`):
```bash
docker compose up -d
```
Defaults are user/password `shortener`/`shortener`; override with `DB_USERNAME`, `DB_PASSWORD`, `DB_URL`. The schema is created by Hibernate (`ddl-auto=update`).

Backend (http://localhost:8080):
```bash
cd backend
mvn spring-boot:run
```

Frontend (http://localhost:5173):
```bash
cd frontend
npm install
cp .env.example .env
npm run dev
```

## Verify
- Backend health: `GET http://localhost:8080/api/health` (also `/actuator/health`)
- Frontend dashboard shows "Backend is reachable" when the backend is running.
- Build checks: `mvn test` (backend), `npm run build` (frontend).

## API
- `POST /api/urls` body `{"url": "https://example.com"}` creates a short URL (201). Submitting the same URL again returns the existing one.
- `GET /api/urls` lists all short URLs, newest first.
- `GET /{code}` redirects (302) to the original URL; unknown codes return 404.
- Only `http`/`https` URLs are accepted. The short link base is `app.base-url` (`APP_BASE_URL`, default `http://localhost:8080`).

## Layout
- `backend/` – layered Spring Boot app under `com.apa.assessment` (controller / service / repository / entity / dto / mapper / exception / util), backed by MySQL.
- `frontend/` – Vue 3 + Router + Axios (`src/services/api.js`, base URL from `VITE_API_BASE_URL`) + Lucide icons.
- CORS allows `http://localhost:5173` for `/api/**` (`app.cors.allowed-origins` in `application.yml`).
- PWA: `public/manifest.webmanifest` is in place; register a service worker in `src/main.js` when needed.
