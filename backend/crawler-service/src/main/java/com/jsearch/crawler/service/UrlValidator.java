package com.jsearch.crawler.service;

import org.springframework.stereotype.Service;

import java.net.URI;

@Service
public class UrlValidator {

    public boolean isValid(String url) {

        if (url == null || url.isBlank()) {
            return false;
        }

        try {
            URI uri = URI.create(url);

            String scheme = uri.getScheme();

            if (scheme == null) {
                return false;
            }

            return scheme.equalsIgnoreCase("http")
                    || scheme.equalsIgnoreCase("https");

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}