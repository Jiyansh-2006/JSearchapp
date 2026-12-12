# JSearch

JSearch is a web search application with a React frontend, a Spring Boot search
service, and a crawler service. Search providers and optional AI summaries are
configured server-side; provider coverage depends on the configured services
and does not guarantee that every public website is indexed.

## Project layout

- `frontend/` - React/Vite UI and Express API proxy
- `backend/search-service/` - Spring Boot search API
- `backend/crawler-service/` - Spring Boot crawler API
- `docker-compose.yml` - local MySQL, Redis, and backend services

## Run locally

Prerequisites: Docker Desktop, Node.js 22+, and npm.

1. Copy `.env.example` to `.env` and replace all sample values with unique
   secrets. Do not commit `.env`.
2. Start the databases and backend services:

   ```powershell
   docker compose up --build -d
   ```

3. Install and start the frontend:

   ```powershell
   cd frontend
   npm ci
   npm run dev
   ```

Open `http://localhost:3000`. The frontend defaults to the search service at
`http://localhost:8081/api` and crawler at `http://localhost:8082`.

Optional external provider and AI keys can be set in the server environment.
See [frontend/README.md](./frontend/README.md) for the supported variables and
search behavior.

## Checks

The GitHub Actions workflow runs frontend tests, TypeScript checking, and a
production build, plus the Maven backend verification suite on pushes and pull
requests.

Run the same checks locally:

```powershell
cd frontend
npm ci
npm test
npx tsc --noEmit
npm run build
cd ..
mvn -B -ntp -f backend/pom.xml clean verify
```

CI currently validates builds and tests only; deployment to Zoho Cloud can be
added once the target Zoho service and deployment configuration are selected.
