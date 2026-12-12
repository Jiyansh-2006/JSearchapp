package com.jsearch.crawler.service;

import com.jsearch.crawler.entity.CrawlJob;
import com.jsearch.crawler.entity.CrawlStatus;
import com.jsearch.crawler.entity.CrawlUrl;
import com.jsearch.crawler.model.CrawledPage;
import com.jsearch.crawler.repository.CrawlUrlRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class CrawlerServicesTest {

    @Test
    void urlFilterShouldAllowGeneralInternetPagesIncludingHistoryAndEditorial() {
        UrlFilterService filter = new UrlFilterService();

        assertTrue(filter.isAllowed("https://en.wikipedia.org/wiki/History"));
        assertTrue(filter.isAllowed("https://example.com/editorial/2026-review"));
        assertTrue(filter.isAllowed("https://docs.python.org/3/tutorial/index.html"));
        assertTrue(filter.isAllowed("https://example.com/uploads-guide"));

        assertFalse(filter.isAllowed("https://example.com/login"));
        assertFalse(filter.isAllowed("https://example.com/image.png"));
        assertFalse(filter.isAllowed("http://127.0.0.1:8080/admin"));
        assertFalse(filter.isAllowed("http://169.254.169.254/latest/meta-data"));
        assertFalse(filter.isAllowed("javascript:void(0)"));
    }

    @Test
    void robotsServiceShouldHandleWildcardsRegexMetacharsAndPrecedence() {
        RobotsService robots = new RobotsService();

        String robotsTxt = """
                User-agent: *
                Disallow: /search?
                Disallow: /private/
                Allow: /private/public-page
                Disallow: /*.php$
                """;

        assertFalse(robots.isPathAllowed(robotsTxt, "/search?q=java"));
        assertFalse(robots.isPathAllowed(robotsTxt, "/private/secret"));
        assertTrue(robots.isPathAllowed(robotsTxt, "/private/public-page"));
        assertFalse(robots.isPathAllowed(robotsTxt, "/index.php"));
        assertTrue(robots.isPathAllowed(robotsTxt, "/docs/getting-started"));
    }

    @Test
    void htmlParserShouldStripScriptsAndIncludeMetaDescription() {
        HtmlParser parser = new HtmlParser();
        String html = """
                <html>
                  <head>
                    <title>World History</title>
                    <meta name="description" content="Comprehensive overview of world history." />
                    <script>console.log('ignore me');</script>
                  </head>
                  <body>
                    <script>var hiddenSecret = 123;</script>
                    <style>.x { color: red; }</style>
                    <p>Main article content here.</p>
                    <a href="https://example.com/next">Next</a>
                  </body>
                </html>
                """;

        Document doc = Jsoup.parse(html, "https://example.com/");
        CrawledPage page = parser.parse("https://example.com/", doc);

        assertEquals("World History", page.getTitle());
        assertTrue(page.getContent().contains("Comprehensive overview of world history."));
        assertTrue(page.getContent().contains("Main article content here."));
        assertFalse(page.getContent().contains("hiddenSecret"));
        assertFalse(page.getContent().contains("color: red"));
        assertEquals(1, page.getLinks().size());
        assertEquals("https://example.com/next", page.getLinks().get(0));
    }

    @Test
    void crawlFrontierMarkFailedShouldUseMillisecondsAndRespectMaxAttempts() {
        CrawlUrlRepository repo = Mockito.mock(CrawlUrlRepository.class);
        CrawlFrontierService frontier = new CrawlFrontierService(repo);

        CrawlJob job = new CrawlJob();
        job.setId(1L);

        CrawlUrl staleEntity = new CrawlUrl();
        staleEntity.setId(10L);
        staleEntity.setUrl("https://example.com");
        staleEntity.setJob(job);
        staleEntity.setAttempts(0);

        CrawlUrl dbEntityAttempt1 = new CrawlUrl();
        dbEntityAttempt1.setId(10L);
        dbEntityAttempt1.setUrl("https://example.com");
        dbEntityAttempt1.setJob(job);
        dbEntityAttempt1.setAttempts(1);

        when(repo.findById(10L)).thenReturn(Optional.of(dbEntityAttempt1));
        when(repo.save(any(CrawlUrl.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime before = LocalDateTime.now();
        CrawlUrl retried = frontier.markFailed(staleEntity, 3, 5000L);

        assertEquals(CrawlStatus.QUEUED, retried.getStatus());
        assertNotNull(retried.getNextAttemptAt());
        /* Should be ~5 seconds in the future, NOT 5000 seconds (83 minutes)! */
        assertTrue(retried.getNextAttemptAt().isBefore(before.plusSeconds(30)));

        CrawlUrl dbEntityAttempt3 = new CrawlUrl();
        dbEntityAttempt3.setId(10L);
        dbEntityAttempt3.setUrl("https://example.com");
        dbEntityAttempt3.setJob(job);
        dbEntityAttempt3.setAttempts(3);

        when(repo.findById(10L)).thenReturn(Optional.of(dbEntityAttempt3));

        CrawlUrl failed = frontier.markFailed(staleEntity, 3, 5000L);
        assertEquals(CrawlStatus.FAILED, failed.getStatus());
        assertNull(failed.getNextAttemptAt());
    }
}
