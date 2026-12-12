package com.jsearch.crawler;

import com.jsearch.crawler.entity.CrawlJob;
import com.jsearch.crawler.entity.CrawlJobStatus;
import com.jsearch.crawler.entity.CrawlStatus;
import com.jsearch.crawler.entity.CrawlUrl;
import com.jsearch.crawler.repository.CrawlJobRepository;
import com.jsearch.crawler.repository.CrawlUrlRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class CrawlerPostgreSqlIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("jsearch_crawler_test")
                    .withUsername("jsearch_crawler_test")
                    .withPassword("jsearch_crawler_test_password");

    @BeforeAll
    static void setUtcTimezone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void restoreTimezone() {
        TimeZone.setDefault(
                TimeZone.getTimeZone("Asia/Kolkata")
        );
    }

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                POSTGRES::getJdbcUrl
        );

        registry.add(
                "spring.datasource.username",
                POSTGRES::getUsername
        );

        registry.add(
                "spring.datasource.password",
                POSTGRES::getPassword
        );

        registry.add(
                "spring.datasource.driver-class-name",
                () -> "org.postgresql.Driver"
        );

        registry.add(
                "spring.jpa.database-platform",
                () -> "org.hibernate.dialect.PostgreSQLDialect"
        );

        registry.add(
                "spring.jpa.hibernate.ddl-auto",
                () -> "create-drop"
        );

        registry.add(
                "spring.jpa.properties.hibernate.jdbc.time_zone",
                () -> "UTC"
        );
    }

    @Autowired
    private CrawlJobRepository crawlJobRepository;

    @Autowired
    private CrawlUrlRepository crawlUrlRepository;

    @Test
    void shouldLoadApplicationContext() {
        assertNotNull(crawlJobRepository);
        assertNotNull(crawlUrlRepository);
    }

    @Test
    void shouldPersistCrawlJobInPostgreSql() {

        CrawlJob job = new CrawlJob();

        job.setSeedUrl("https://example.com");
        job.setStatus(CrawlJobStatus.RUNNING);
        job.setStartedAt(LocalDateTime.now());

        job.setPagesCrawled(5);
        job.setPagesFailed(1);
        job.setPagesQueued(3);
        job.setDomainsVisited(2);

        CrawlJob saved = crawlJobRepository.saveAndFlush(job);

        assertNotNull(saved.getId());
        assertEquals(
                "https://example.com",
                saved.getSeedUrl()
        );
        assertEquals(
                CrawlJobStatus.RUNNING,
                saved.getStatus()
        );
        assertEquals(5, saved.getPagesCrawled());
        assertEquals(1, saved.getPagesFailed());
        assertEquals(3, saved.getPagesQueued());
        assertEquals(2, saved.getDomainsVisited());
    }

    @Test
    void shouldPersistCrawlUrlWithJobRelationship() {

        CrawlJob job = new CrawlJob();

        job.setSeedUrl("https://example.com");
        job.setStatus(CrawlJobStatus.RUNNING);
        job.setStartedAt(LocalDateTime.now());

        job = crawlJobRepository.saveAndFlush(job);

        CrawlUrl crawlUrl = new CrawlUrl();

        crawlUrl.setUrl(
                "https://example.com/test-page"
        );

        crawlUrl.setUrlHash(
                "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
        );

        crawlUrl.setStatus(CrawlStatus.QUEUED);
        crawlUrl.setDepth(1);
        crawlUrl.setAttempts(0);
        crawlUrl.setJob(job);

        CrawlUrl saved = crawlUrlRepository.saveAndFlush(crawlUrl);

        assertNotNull(saved.getId());
        assertEquals(
                "https://example.com/test-page",
                saved.getUrl()
        );
        assertEquals(
                CrawlStatus.QUEUED,
                saved.getStatus()
        );
        assertEquals(1, saved.getDepth());
        assertEquals(0, saved.getAttempts());
        assertNotNull(saved.getJob());
        assertEquals(job.getId(), saved.getJob().getId());
    }

    @Test
    void shouldSupportLongUrlsInPostgreSql() {

        CrawlJob job = new CrawlJob();

        job.setSeedUrl("https://example.com");
        job.setStatus(CrawlJobStatus.RUNNING);
        job.setStartedAt(LocalDateTime.now());

        job = crawlJobRepository.saveAndFlush(job);

        String longUrl =
                "https://example.com/"
                        + "a".repeat(2020);

        CrawlUrl crawlUrl = new CrawlUrl();

        crawlUrl.setUrl(longUrl);

        crawlUrl.setUrlHash(
                "abcdefabcdefabcdefabcdefabcdefabcdefabcdefabcdefabcdefabcdefabcd"
        );

        crawlUrl.setStatus(CrawlStatus.QUEUED);
        crawlUrl.setDepth(2);
        crawlUrl.setAttempts(0);
        crawlUrl.setJob(job);

        CrawlUrl saved =
                crawlUrlRepository.saveAndFlush(crawlUrl);

        assertNotNull(saved.getId());
        assertEquals(
                longUrl,
                saved.getUrl()
        );
        assertEquals(
                2040,
                saved.getUrl().length()
        );
    }
}