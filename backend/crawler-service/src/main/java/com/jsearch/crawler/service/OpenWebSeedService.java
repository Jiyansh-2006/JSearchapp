package com.jsearch.crawler.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class OpenWebSeedService {

    private static final List<String> DEFAULT_OPEN_WEB_SEEDS = List.of(
            "https://en.wikipedia.org/wiki/Portal:Current_events",
            "https://news.ycombinator.com/",
            "https://developer.mozilla.org/en-US/docs/Web",
            "https://github.com/explore",
            "https://arxiv.org/",
            "https://dev.to/"
    );

    private final UrlValidator urlValidator;
    private final UrlNormalizer urlNormalizer;
    private final UrlFilterService urlFilterService;

    public OpenWebSeedService(
            UrlValidator urlValidator,
            UrlNormalizer urlNormalizer,
            UrlFilterService urlFilterService
    ) {
        this.urlValidator = urlValidator;
        this.urlNormalizer = urlNormalizer;
        this.urlFilterService = urlFilterService;
    }

    public List<String> discoverSeeds(String topic) {
        if (topic == null || topic.isBlank()) {
            return DEFAULT_OPEN_WEB_SEEDS;
        }

        Set<String> seeds = new LinkedHashSet<>();

        try {
            String encoded = URLEncoder.encode(topic.trim(), StandardCharsets.UTF_8);
            Document ddg = Jsoup.connect("https://html.duckduckgo.com/html/?q=" + encoded)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .timeout(10_000)
                    .get();

            for (Element link : ddg.select("a.result__a")) {
                String href = extractTargetUrl(link.absUrl("href"));
                if (isGoodSeed(href)) {
                    seeds.add(urlNormalizer.normalize(href));
                    if (seeds.size() >= 10) {
                        break;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("OpenWebSeedService DuckDuckGo discovery fallback: " + e.getMessage());
        }

        /*
         * Always ensure at least Wikipedia topic search or default hubs are present
         * if live discovery was rate-limited or empty.
         */
        if (seeds.isEmpty()) {
            String wikiSlug = URLEncoder.encode(topic.trim().replace(' ', '_'), StandardCharsets.UTF_8);
            seeds.add("https://en.wikipedia.org/wiki/" + wikiSlug);
            seeds.addAll(DEFAULT_OPEN_WEB_SEEDS);
        }

        return new ArrayList<>(seeds);
    }

    private boolean isGoodSeed(String url) {
        if (url == null || !urlValidator.isValid(url)) {
            return false;
        }
        String normalized = urlNormalizer.normalize(url);
        return normalized != null && urlFilterService.isAllowed(normalized);
    }

    private String extractTargetUrl(String href) {
        if (href == null || href.isBlank()) {
            return null;
        }
        try {
            URI uri = URI.create(href);
            String host = uri.getHost();
            if (host != null && host.contains("duckduckgo.com") && uri.getRawQuery() != null) {
                for (String param : uri.getRawQuery().split("&")) {
                    if (param.startsWith("uddg=")) {
                        return java.net.URLDecoder.decode(param.substring(5), StandardCharsets.UTF_8);
                    }
                }
            }
            return href;
        } catch (Exception e) {
            return null;
        }
    }
}
