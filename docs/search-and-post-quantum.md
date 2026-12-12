# Broad web search and post-quantum TLS

## Broad web search

The app combines results from its own indexed pages with Brave Search API results. Brave's key is read only by the Express server; it is never sent to the browser. Add it to the workspace `.env` or `frontend/.env` for local development:

```dotenv
BRAVE_SEARCH_API_KEY=your-key
```

Keep the real key out of source control. For AWS, inject it into the Express service from AWS Secrets Manager or another managed secret store. The app falls back to its existing DuckDuckGo HTML results if the Brave key is absent or the provider is unavailable.

The crawler's authenticated indexing client also requires `SEARCH_SERVICE_API_KEY` or `JSEARCH_API_KEY` to be supplied by the runtime. No API key is embedded in the application configuration. Rotate any previously exposed key before using it in a deployment.

Brave's Web Search API returns up to 20 results per request and supports up to 10 pages. This gives broad coverage, not a guarantee that every public URL exists in the results: no index contains every page, and private, blocked, newly published, or de-indexed content may not appear. Queries are sent to Brave when the key is configured; account for provider terms, usage limits, cost, and query privacy.

The Images, News, and Videos tabs use Brave's matching vertical endpoints when the account has access to them. If a vertical endpoint is unavailable, the app falls back to Wikimedia Commons, Google News/Hacker News, or YouTube respectively. Code results use GitHub repository search and Stack Overflow; Academic results use arXiv. The selected category and safe-search setting are sent to the server for each request.

The local crawler remains a supplemental index. Continue to honor site access rules and crawl limits; do not treat search-provider snippets as permission to crawl or republish full pages.

Run the focused server-side search tests from `frontend` with `npm test`.

## AWS post-quantum TLS

Terminate public HTTPS at Amazon CloudFront. AWS documents hybrid quantum-safe TLS 1.3 key exchanges (`X25519MLKEM768` and `SecP256r1MLKEM768`) for viewer-to-CloudFront connections.

For a CloudFront distribution:

1. Attach the custom domain and an ACM certificate issued in `us-east-1`.
2. Set the viewer protocol policy to `Redirect HTTP to HTTPS`.
3. Set the viewer certificate minimum protocol policy to `TLSv1.3_2025` to require TLS 1.3. This excludes TLS 1.2-only clients. If client compatibility requires TLS 1.2, use `TLSv1.2_2025`; post-quantum key exchange is negotiated only when TLS 1.3 is used and the client supports it.
4. Keep the origins private where possible, and use HTTPS from CloudFront to each origin. Viewer-to-CloudFront PQ key exchange does not by itself prove that the separate CloudFront-to-origin connection is post-quantum.
5. After deployment, verify the negotiated TLS version and key-exchange group with a client that supports hybrid post-quantum TLS. Local `http://localhost` traffic is not PQ-protected.

This configures transport key exchange at the public edge; it does not make database encryption, stored secrets, signatures, or every internal network hop post-quantum. Do not implement custom cryptography.

References:

- [Brave Search API: Web Search](https://api-dashboard.search.brave.com/documentation/services/web-search)
- [Brave Search API: Images, News, and Videos](https://api-dashboard.search.brave.com/documentation)
- [CloudFront supported protocols, ciphers, and quantum-safe key exchanges](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/secure-connections-supported-viewer-protocols-ciphers.html)
- [NIST post-quantum cryptography standards](https://csrc.nist.gov/projects/post-quantum-cryptography)
