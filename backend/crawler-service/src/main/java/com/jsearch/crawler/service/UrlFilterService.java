package com.jsearch.crawler.service;

import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.URI;
import java.util.Locale;
import java.util.Set;

@Service
public class UrlFilterService {

    private static final int MAX_URL_LENGTH = 2048;

    private static final Set<String> BLOCKED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp", ".svg", ".ico", ".bmp", ".tiff",
            ".pdf", ".zip", ".rar", ".7z", ".tar", ".gz", ".bz2",
            ".mp3", ".wav", ".ogg", ".flac", ".mp4", ".avi", ".mov", ".mkv", ".webm",
            ".css", ".js", ".mjs", ".map", ".woff", ".woff2", ".ttf", ".eot", ".otf",
            ".xml", ".rss", ".atom", ".exe", ".dmg", ".iso", ".apk", ".bin"
    );

    private static final Set<String> BLOCKED_EXACT_PATH_SEGMENTS = Set.of(
            "login", "logout", "signin", "signout", "signup", "register",
            "wp-login.php", "wp-admin"
    );

    public boolean isAllowed(String rawUrl) {

        if (rawUrl == null || rawUrl.isBlank()) {
            return false;
        }

        String trimmed = rawUrl.trim();
        if (trimmed.length() > MAX_URL_LENGTH) {
            return false;
        }

        try {
            URI uri = URI.create(trimmed);

            String scheme = uri.getScheme();
            if (scheme == null ||
                    !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
                return false;
            }

            String host = uri.getHost();
            if (host == null || host.isBlank()) {
                return false;
            }

            if (isPrivateOrLocalHost(host)) {
                return false;
            }

            String path = uri.getPath() == null
                    ? ""
                    : uri.getPath().toLowerCase(Locale.ROOT);

            for (String extension : BLOCKED_EXTENSIONS) {
                if (path.endsWith(extension)) {
                    return false;
                }
            }

            /*
             * Block MediaWiki Special: namespace and action traps,
             * without blocking normal pages containing words like /history or /editorial.
             */
            if (path.contains("/special:") || path.contains("/w/index.php")) {
                return false;
            }

            String[] segments = path.split("/");
            for (String segment : segments) {
                if (!segment.isEmpty() && BLOCKED_EXACT_PATH_SEGMENTS.contains(segment)) {
                    return false;
                }
            }

            String query = uri.getQuery();
            if (query != null) {
                String lowerQuery = query.toLowerCase(Locale.ROOT);
                if (lowerQuery.contains("action=edit")
                        || lowerQuery.contains("action=history")
                        || lowerQuery.contains("action=delete")
                        || lowerQuery.contains("action=raw")
                        || lowerQuery.contains("printable=yes")) {
                    return false;
                }
            }

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    private boolean isPrivateOrLocalHost(String host) {
        String lowerHost = host.toLowerCase(Locale.ROOT);
        if (lowerHost.equals("localhost")
                || lowerHost.endsWith(".local")
                || lowerHost.endsWith(".internal")
                || lowerHost.equals("0.0.0.0")
                || lowerHost.equals("::1")
                || lowerHost.equals("[::1]")) {
            return true;
        }

        try {
            InetAddress address = InetAddress.getByName(lowerHost);
            return address.isAnyLocalAddress()
                    || address.isLoopbackAddress()
                    || address.isLinkLocalAddress()
                    || address.isSiteLocalAddress();
        } catch (Exception e) {
            return false;
        }
    }
}
