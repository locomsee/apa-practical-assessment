# APA Practical Assessment

Spring Boot (Java 21) backend + Vue 3 (Vite) frontend scaffold.

## Prerequisites
- JDK 21, Maven 3.9+
- Node 20+ / npm

## Run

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

## Layout
- `backend/` – layered Spring Boot app under `com.apa.assessment` (controller / service / repository / model / dto / mapper / exception / util). No database yet.
- `frontend/` – Vue 3 + Router + Axios (`src/services/api.js`, base URL from `VITE_API_BASE_URL`) + Lucide icons.
- CORS allows `http://localhost:5173` for `/api/**` (`app.cors.allowed-origins` in `application.yml`).
- PWA: `public/manifest.webmanifest` is in place; register a service worker in `src/main.js` when needed.
