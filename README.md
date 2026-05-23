# AiForge

AiForge is a full-stack AI productivity dashboard for tracking quota usage, balance, and time-windowed limits. The project includes a Spring Boot backend and a Vue 3 + Vite frontend.

## What it shows

- Current available quota
- 5-hour usage window with reset countdown
- 7-day usage window with reset schedule
- Bonus balance and automatic application of extra credit

## Tech Stack

- Backend: Spring Boot 3.2.6, Java 17
- Frontend: Vue 3, Vite

## Project Structure

- `backend/` - Spring Boot application
- `frontend/` - Vue application

## Requirements

- JDK 17
- Node.js 18+ and npm
- Maven 3.9+

## Run Locally

### Backend

```bash
cd backend
mvn spring-boot:run
```

If your terminal does not have `JAVA_HOME` configured, set it to the installed JDK 17 path first.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## Default URLs

- Frontend: http://localhost:5173/
- Backend: http://localhost:8080/
- Health check: http://localhost:8080/actuator/health

## Notes

- The backend includes a helper script at `backend/start-backend.bat` for launching with a fixed JDK path on Windows.
- The frontend currently serves the quota dashboard UI shown in the screenshots.