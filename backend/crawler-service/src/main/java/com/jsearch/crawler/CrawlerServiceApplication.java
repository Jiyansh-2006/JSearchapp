package com.jsearch.crawler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CrawlerServiceApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                CrawlerServiceApplication.class,
                args
        );
    }
}