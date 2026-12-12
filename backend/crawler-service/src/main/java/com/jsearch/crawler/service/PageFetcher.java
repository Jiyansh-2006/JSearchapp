package com.jsearch.crawler.service;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

@Service
public class PageFetcher {

    private static final String USER_AGENT =
            "Mozilla/5.0 (compatible; JSearchBot/2.0; +https://jsearch.dev/bot)";

    private static final int TIMEOUT_MS = 15_000;

    public Document fetch(String url) throws Exception {

        Connection.Response response = Jsoup.connect(url)
                .userAgent(USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "en-US,en;q=0.9")
                .timeout(TIMEOUT_MS)
                .followRedirects(true)
                .ignoreHttpErrors(false)
                .ignoreContentType(true)
                .maxBodySize(5 * 1024 * 1024)
                .execute();

        String contentType = response.contentType();
        if (contentType != null) {
            String lower = contentType.toLowerCase();
            if (!lower.contains("text/html")
                    && !lower.contains("application/xhtml+xml")
                    && !lower.contains("text/plain")) {
                return null;
            }
        }

        return response.parse();
    }
}
