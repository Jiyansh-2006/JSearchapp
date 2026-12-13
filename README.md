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

CI currently validates builds and tests only; it does not deploy the application.

## Firebase deployment target

The application needs Firebase Hosting together with Cloud Run; Firebase Hosting
alone cannot run the Express API proxy or the Spring services. Hosting serves
the built Vite assets and rewrites API and page requests to the `jsearch-web`
Cloud Run service in `asia-south1`. The Express frontend and both Spring services
must be deployed as separate Cloud Run services.

The Firebase project is `jsearch-d37d8`. The backend also requires persistent
MySQL and Redis services, plus server-side API/provider keys. Configure these
through Cloud Run secrets and environment variables; do not commit credentials.
The crawler service requires a separate `JSEARCH_CRAWLER_API_KEY` shared only
between the Express service and crawler service.
Cloud Run requires a linked Cloud Billing account, and managed database/cache
services may incur charges.

## Free-tier prototype option

For a $0 prototype, `render.yaml` defines the Express frontend and both Spring
services as Render Free Docker services. Use Neon Free for PostgreSQL and
Upstash Free for Redis; their connection details are entered as Render
environment-group secrets and are not stored in this repository.

Render Free services have 512 MB RAM and sleep after 15 minutes without
requests. The 750 monthly free service-hours are shared across the workspace.
Neon Free currently includes 1 GB per project and 100 compute-hours per month;
Upstash Free currently lists 250 MB, 500,000 commands, and 10 GB monthly
bandwidth. These limits can change, and this setup is for a demo rather than
production. In particular, avoid Render Free Postgres for lasting data because
it expires after 30 days.

To prepare the services:

1. Confirm your Neon PostgreSQL database is available in a region close to
   Singapore. Keep its connection details private.
2. In Render, choose **New > Blueprint** and connect this repository. The
   Blueprint creates the Express frontend, both Spring services, and a Render
   Key Value instance for Redis. When prompted for the
   `jsearch-render-datastores` environment group, enter the Neon JDBC URL and
   database username/password. The Redis URL is wired automatically to the
   search service over Render's private network.
3. The Blueprint generates `JSEARCH_CRAWLER_API_KEY` and shares it only with
   the Express and crawler services. Do not copy it into source files or send
   it in chat.
4. The search service's API keys are stored as hashes in PostgreSQL. There is
   currently no first-key bootstrap flow, so crawler indexing into the search
   database must be initialized before setting `JSEARCH_API_KEY` on the
   frontend and `SEARCH_SERVICE_API_KEY` on the crawler. The frontend's live
   provider fallback can still serve web results without this key.

Free services can sleep, restart, or reach their included usage limits. Review
each provider's current limits before applying the Blueprint. Do not add a
payment method if you want to remain strictly within $0 usage.



Have a look if you want to have access to our chrome extension
https://drive.google.com/file/d/1BT2bNd5XHQx5wnMRVelGUOUyPrrbzY53/view?usp=sharing

just download the zip file, open chrome extension, enable developer mode, and load and unpack the zip file
