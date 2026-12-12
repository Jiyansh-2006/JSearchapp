package com.jsearch.crawler.service;

import com.jsearch.crawler.model.CrawledPage;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

@Service
public class CrawlService {

    private final PageFetcher pageFetcher;
    private final HtmlParser htmlParser;
    private final UrlNormalizer urlNormalizer;
    private final UrlValidator urlValidator;
    private final RobotsService robotsService;

    public CrawlService(
            PageFetcher pageFetcher,
            HtmlParser htmlParser,
            UrlNormalizer urlNormalizer,
            UrlValidator urlValidator,
            RobotsService robotsService
    ) {
        this.pageFetcher = pageFetcher;
        this.htmlParser = htmlParser;
        this.urlNormalizer = urlNormalizer;
        this.urlValidator = urlValidator;
        this.robotsService = robotsService;
    }

    public CrawledPage crawl(String rawUrl)
            throws Exception {

        if (!urlValidator.isValid(rawUrl)) {
            throw new IllegalArgumentException(
                    "Only HTTP and HTTPS URLs are supported"
            );
        }

        String url = urlNormalizer.normalize(rawUrl);
        if (url == null) {
            throw new IllegalArgumentException(
                    "Unable to normalize URL: " + rawUrl
            );
        }

        if (!robotsService.isAllowed(url)) {
            throw new IllegalStateException(
                    "Crawling is not allowed by robots.txt"
            );
        }

        Document document = pageFetcher.fetch(url);
        if (document == null) {
            return null;
        }

        return htmlParser.parse(url, document);
    }
}
