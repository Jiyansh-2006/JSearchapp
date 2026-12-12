package com.jsearch.search.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AsyncAutoIndexService {

    private static final String USER_AGENT =
            "Mozilla/5.0 (compatible; JSearchBot/2.0; +https://jsearch.dev/bot)";

    private final DocumentService documentService;

    public AsyncAutoIndexService(DocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * Asynchronously fetches and indexes newly discovered live internet URLs
     * so subsequent searches benefit from JSearch's local BM25 inverted index.
     */
    @Async("autoIndexTaskExecutor")
    public void indexLiveResults(List<LiveWebSearchService.LiveWebResult> results) {
        if (results == null || results.isEmpty()) {
            return;
        }

        int indexed = 0;
        for (LiveWebSearchService.LiveWebResult result : results) {
            if (indexed >= 5) {
                break;
            }
            if (result.url() == null || result.url().isBlank()) {
                continue;
            }

            try {
                String content = fetchPageTextOrFallback(result);
                if (content != null && !content.isBlank()) {
                    documentService.createDocument(
                            result.url(),
                            result.title(),
                            content
                    );
                    indexed++;
                }
            } catch (Exception ignored) {
                /* Background auto-indexing must never surface errors. */
            }
        }
    }

    private String fetchPageTextOrFallback(LiveWebSearchService.LiveWebResult result) {
        try {
            Document doc = Jsoup.connect(result.url())
                    .userAgent(USER_AGENT)
                    .timeout(5000)
                    .followRedirects(true)
                    .maxBodySize(2 * 1024 * 1024)
                    .get();

            if (doc.body() != null) {
                Element cleanBody = doc.body().clone();
                cleanBody.select("script, style, noscript, template, svg").remove();
                String text = cleanBody.text().trim();
                if (!text.isBlank()) {
                    return text;
                }
            }
        } catch (Exception ignored) {
        }
        return result.snippet();
    }
}
