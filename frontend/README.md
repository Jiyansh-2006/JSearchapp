# JSearch frontend

The frontend is a React/Vite single-page application served by an Express API
proxy. The proxy routes searches to the Spring search service and crawler, and
keeps provider credentials on the server.

## Run locally

Prerequisites: Node.js and npm. Start the Spring search service and crawler
separately, then from this directory run:

```powershell
npm install
Copy-Item .env.example .env
npm run dev
```

The development server listens on `http://localhost:3000` by default. Configure
the service URLs in `.env` if your local services use different addresses:

| Variable | Purpose |
| --- | --- |
| `PORT` | Express/Vite server port (default `3000`) |
| `JSEARCH_BACKEND_URL` | Spring search API base URL (default `http://localhost:8081/api`) |
| `JSEARCH_CRAWLER_URL` | Crawler service base URL (default `http://localhost:8082`) |
| `JSEARCH_API_KEY` | Server-side key used to authenticate with the search service |
| `BRAVE_SEARCH_API_KEY` | Optional server-side key for broader web and vertical search; DuckDuckGo and Bing RSS are used as web fallbacks |
| `GEMINI_API_KEY` | Optional key for AI-generated overviews |
| `PUBLIC_SITE_URL` | Deployed site origin used by the production sitemap, e.g. `https://search.example.com` |
| `VITE_PUBLIC_SITE_URL` | Public site origin used for browser-generated canonical URLs and metadata |

Never put provider or backend API keys in `VITE_*` variables; Vite exposes those
values to the browser. `PUBLIC_SITE_URL` and `VITE_PUBLIC_SITE_URL` should be
origins without a path. Production sitemap generation returns a clear error if
`PUBLIC_SITE_URL` is unset or invalid.

## Tests and production build

```powershell
npm test
npx tsc --noEmit --target ES2022 --module ESNext --moduleResolution bundler --jsx react-jsx --lib ES2022,DOM --allowSyntheticDefaultImports src/main.tsx
npm run build
```

Run the production server after building with `npm start`.

## Search history and settings

Search history, theme, and search preferences are stored in the user's browser
using `localStorage`; they are not shared across browsers or sent to the server.
Search language, SafeSearch, and date range are passed through to providers that
support them. Provider coverage and filtering depend on each provider; results
cannot guarantee that every public website is indexed.

AI Overviews are shown alongside results in every search category. Set
`GEMINI_API_KEY` on the server to enable generated summaries; without it, JSearch
shows a source-grounded summary instead.

## Search-engine metadata

The Express server includes route-specific titles, descriptions, canonical URLs,
robots directives, Open Graph/Twitter metadata, and JSON-LD in the initial HTML;
the browser refreshes those values after navigation. `/robots.txt` and
`/sitemap.xml` are served by Express. The sitemap intentionally lists only the
homepage and About page; private settings/history and query-result URLs are
excluded, and search result pages are marked `noindex` to avoid thin duplicate
pages. The app content remains client-rendered, so crawlers should support
JavaScript for full page content. Configure both public URL variables for the
deployed domain and submit the sitemap to the relevant webmaster tools.

Search results also provide a Shopping category with direct store-search links.
Music queries surface Spotify and YouTube search links when the query or matching
result identifies a music topic. Official homepages are promoted when a matching
provider result is available.

Queries that combine a topic with a social/video/music platform (for example,
`Doraemon Facebook`) are treated as a topic search plus a direct platform-search
shortcut. The shortcut opens the platform's own search page; it does not claim
that JSearch has verified individual posts or videos.
