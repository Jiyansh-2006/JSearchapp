package com.jsearch.crawler.service;

import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;

@Service
public class UrlNormalizer {

    public String normalize(String url) {

        if (url == null || url.isBlank()) {
            return null;
        }

        try {
            URI uri = new URI(url.trim());

            String scheme = uri.getScheme();
            String host = uri.getHost();

            if (scheme == null || host == null) {
                return null;
            }

            scheme = scheme.toLowerCase();
            host = host.toLowerCase();

            int port = uri.getPort();

            boolean defaultPort =
                    (scheme.equals("http") && port == 80) ||
                            (scheme.equals("https") && port == 443);

            StringBuilder normalized = new StringBuilder();

            normalized
                    .append(scheme)
                    .append("://")
                    .append(host);

            if (port != -1 && !defaultPort) {
                normalized.append(":").append(port);
            }

            String path = uri.getPath();

            if (path == null || path.isBlank()) {
                path = "/";
            }

            if (path.length() > 1 && path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }

            normalized.append(path);

            if (uri.getQuery() != null && !uri.getQuery().isBlank()) {
                normalized.append("?").append(uri.getQuery());
            }

            return normalized.toString();

        } catch (URISyntaxException e) {
            return null;
        }
    }
}