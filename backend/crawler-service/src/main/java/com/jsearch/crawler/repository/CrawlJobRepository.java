package com.jsearch.crawler.repository;

import com.jsearch.crawler.entity.CrawlJob;
import com.jsearch.crawler.entity.CrawlJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CrawlJobRepository
        extends JpaRepository<CrawlJob, Long> {

    List<CrawlJob> findTop20ByOrderByIdDesc();

    List<CrawlJob> findByStatusOrderByIdDesc(
            CrawlJobStatus status
    );
}