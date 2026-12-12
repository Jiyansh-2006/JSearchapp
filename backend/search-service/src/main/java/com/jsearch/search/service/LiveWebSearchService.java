package com.jsearch.search.service;

import org.jsoup.Jsoup;
import org.springframework.boot.json.JsonParser;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
public class LiveWebSearchService {

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";

    private final boolean enabled;
    private final HttpClient httpClient;
    private final JsonParser jsonParser = JsonParserFactory.getJsonParser();

    public LiveWebSearchService(
            @Value("${jsearch.web-search.enabled:true}") boolean enabled
    ) {
        this.enabled = enabled;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public List<LiveWebResult> searchWeb(String query, int limit) {
        if (!enabled || query == null || query.isBlank()) {
            return List.of();
        }

        int targetLimit = Math.max(1, Math.min(limit, 30));

        CompletableFuture<List<LiveWebResult>> ddgFuture =
                CompletableFuture.supplyAsync(() -> fetchDuckDuckGo(query, targetLimit));

        CompletableFuture<List<LiveWebResult>> wikiFuture =
                CompletableFuture.supplyAsync(() -> fetchWikipedia(query, Math.min(6, targetLimit)));

        Map<String, LiveWebResult> merged = new LinkedHashMap<>();

        try {
            List<LiveWebResult> ddgResults = ddgFuture.get(4500, TimeUnit.MILLISECONDS);
            for (LiveWebResult item : ddgResults) {
                merged.putIfAbsent(normalizeUrlKey(item.url()), item);
            }
        } catch (Exception ignored) {
        }

        try {
            List<LiveWebResult> wikiResults = wikiFuture.get(4500, TimeUnit.MILLISECONDS);
            for (LiveWebResult item : wikiResults) {
                merged.putIfAbsent(normalizeUrlKey(item.url()), item);
            }
        } catch (Exception ignored) {
        }

        List<LiveWebResult> finalResults = new ArrayList<>(merged.values());
        if (finalResults.size() > targetLimit) {
            return finalResults.subList(0, targetLimit);
        }
        return finalResults;
    }

    private List<LiveWebResult> fetchDuckDuckGo(String query, int limit) {
        List<LiveWebResult> results = new ArrayList<>();
        try {
            String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
            org.jsoup.nodes.Document doc = Jsoup.connect("https://html.duckduckgo.com/html/?q=" + encoded)
                    .userAgent(USER_AGENT)
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .timeout(4000)
                    .get();

            for (org.jsoup.nodes.Element resultEl : doc.select("div.result")) {
                org.jsoup.nodes.Element titleLink = resultEl.selectFirst("a.result__a");
                if (titleLink == null) {
                    continue;
                }

                String title = titleLink.text().trim();
                String rawHref = titleLink.absUrl("href");
                String targetUrl = unwrapDuckDuckGoUrl(rawHref);

                if (title.isBlank() || targetUrl == null || !isHttpUrl(targetUrl)) {
                    continue;
                }

                org.jsoup.nodes.Element snippetEl = resultEl.selectFirst("a.result__snippet, div.result__snippet");
                String snippet = snippetEl != null ? snippetEl.text().trim() : "";

                results.add(new LiveWebResult(title, targetUrl, snippet));
                if (results.size() >= limit) {
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        return results;
    }

    @SuppressWarnings("unchecked")
    private List<LiveWebResult> fetchWikipedia(String query, int limit) {
        List<LiveWebResult> results = new ArrayList<>();
        try {
            String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
            String apiUrl = "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch="
                    + encoded + "&srlimit=" + limit + "&utf8=&format=json";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .timeout(Duration.ofSeconds(4))
                    .header("User-Agent", "JSearchEngine/2.0 (https://jsearch.dev)")
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return results;
            }

            Map<String, Object> root = jsonParser.parseMap(response.body());
            Object queryObj = root.get("query");
            if (!(queryObj instanceof Map<?, ?> queryMap)) {
                return results;
            }
            Object searchObj = queryMap.get("search");
            if (!(searchObj instanceof List<?> items)) {
                return results;
            }

            for (Object itemObj : items) {
                if (!(itemObj instanceof Map<?, ?> item)) {
                    continue;
                }
                Object titleObj = item.get("title");
                if (titleObj == null) {
                    continue;
                }
                String title = titleObj.toString().trim();
                if (title.isBlank()) {
                    continue;
                }

                String rawSnippet = item.get("snippet") != null ? item.get("snippet").toString() : "";
                String cleanSnippet = Jsoup.parse(rawSnippet).text().trim();
                String slug = URLEncoder.encode(title.replace(' ', '_'), StandardCharsets.UTF_8)
                        .replace("+", "%20");
                String url = "https://en.wikipedia.org/wiki/" + slug;

                results.add(new LiveWebResult(title + " - Wikipedia", url, cleanSnippet));
                if (results.size() >= limit) {
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        return results;
    }

    private String unwrapDuckDuckGoUrl(String href) {
        if (href == null || href.isBlank()) {
            return null;
        }
        try {
            URI uri = URI.create(href);
            String host = uri.getHost();
            if (host != null && host.contains("duckduckgo.com") && uri.getRawQuery() != null) {
                for (String param : uri.getRawQuery().split("&")) {
                    if (param.startsWith("uddg=")) {
                        return URLDecoder.decode(param.substring(5), StandardCharsets.UTF_8);
                    }
                }
            }
            return href;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isHttpUrl(String url) {
        return url.startsWith("http://") || url.startsWith("https://");
    }

    private String normalizeUrlKey(String url) {
        if (url == null) {
            return "";
        }
        String trimmed = url.trim();
        while (trimmed.endsWith("/") && trimmed.length() > 8) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed.toLowerCase();
    }

    public record LiveWebResult(
            String title,
            String url,
            String snippet
    ) {
    }
}
