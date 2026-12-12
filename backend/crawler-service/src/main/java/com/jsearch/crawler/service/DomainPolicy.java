package com.jsearch.crawler.service;

import org.springframework.stereotype.Service;

import java.net.URI;

@Service
public class DomainPolicy {

    public boolean isSameDomain(
            String seedUrl,
            String candidateUrl
    ) {

        try {

            URI seed =
                    URI.create(seedUrl);

            URI candidate =
                    URI.create(candidateUrl);

            String seedHost =
                    seed.getHost();

            String candidateHost =
                    candidate.getHost();

            if (seedHost == null ||
                    candidateHost == null) {

                return false;
            }

            return seedHost.equalsIgnoreCase(
                    candidateHost
            );

        } catch (IllegalArgumentException e) {

            return false;
        }
    }
}