package com.jsearch.crawler.service;

import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Service
public class RobotsService {

    private static final String USER_AGENT = "JSearchBot";
    private static final long CACHE_TTL_MS = 60 * 60 * 1000L; // 1 hour
    private static final int MAX_CACHE_ENTRIES = 2000;

    private final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

    private final Map<String, CachedRobots> robotsCache =
            new ConcurrentHashMap<>();

    public boolean isAllowed(String url) {

        try {
            URI targetUri = URI.create(url);
            String scheme = targetUri.getScheme();
            String authority = targetUri.getAuthority();

            if (scheme == null || authority == null) {
                return false;
            }

            String origin = scheme.toLowerCase() + "://" + authority.toLowerCase();
            String robotsBody = getRobotsBody(origin);

            if (robotsBody == null || robotsBody.isBlank()) {
                return true;
            }

            String path = targetUri.getRawPath();
            if (path == null || path.isBlank()) {
                path = "/";
            }
            if (targetUri.getRawQuery() != null && !targetUri.getRawQuery().isBlank()) {
                path = path + "?" + targetUri.getRawQuery();
            }

            return isPathAllowed(robotsBody, path);

        } catch (Exception e) {
            return true;
        }
    }

    private String getRobotsBody(String origin) {
        long now = System.currentTimeMillis();
        CachedRobots cached = robotsCache.get(origin);
        if (cached != null && now - cached.fetchedAtMs < CACHE_TTL_MS) {
            return cached.body;
        }

        String fetchedBody = fetchRobotsTxt(origin + "/robots.txt");

        if (robotsCache.size() >= MAX_CACHE_ENTRIES) {
            robotsCache.clear();
        }
        robotsCache.put(origin, new CachedRobots(fetchedBody, now));
        return fetchedBody;
    }

    private String fetchRobotsTxt(String robotsUrl) {
        try {
            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(robotsUrl))
                            .timeout(Duration.ofSeconds(5))
                            .header("User-Agent", USER_AGENT)
                            .GET()
                            .build();

            HttpResponse<String> response =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                return response.body();
            }

            /*
             * Per RFC 9309, 4xx (not found / unauthorized / forbidden) means
             * no crawl restrictions are applied; transient 5xx fails open here
             * so general internet sites behind strict CDNs remain crawlable.
             */
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    boolean isPathAllowed(
            String robots,
            String path
    ) {

        if (robots == null || robots.isBlank()) {
            return true;
        }

        List<RobotsGroup> groups = new ArrayList<>();
        RobotsGroup currentGroup = null;
        boolean hasDirectives = false;

        for (String rawLine : robots.split("\\R")) {

            String line = rawLine.trim();

            if (line.isEmpty()) {
                if (currentGroup != null) {
                    groups.add(currentGroup);
                    currentGroup = null;
                    hasDirectives = false;
                }
                continue;
            }

            int commentIndex = line.indexOf('#');
            if (commentIndex >= 0) {
                line = line.substring(0, commentIndex).trim();
            }

            if (line.isEmpty()) {
                continue;
            }

            String lower = line.toLowerCase();

            if (lower.startsWith("user-agent:")) {
                String agent = line.substring(line.indexOf(':') + 1)
                        .trim()
                        .toLowerCase();

                if (currentGroup != null && hasDirectives) {
                    groups.add(currentGroup);
                    currentGroup = new RobotsGroup();
                    hasDirectives = false;
                }

                if (currentGroup == null) {
                    currentGroup = new RobotsGroup();
                }

                currentGroup.userAgents.add(agent);

            } else if (lower.startsWith("disallow:")) {
                if (currentGroup == null) {
                    continue;
                }
                String disallowed = line.substring(line.indexOf(':') + 1).trim();
                currentGroup.disallowPaths.add(disallowed);
                hasDirectives = true;

            } else if (lower.startsWith("allow:")) {
                if (currentGroup == null) {
                    continue;
                }
                String allowed = line.substring(line.indexOf(':') + 1).trim();
                currentGroup.allowPaths.add(allowed);
                hasDirectives = true;
            }
        }

        if (currentGroup != null) {
            groups.add(currentGroup);
        }

        RobotsGroup selectedGroup = null;

        for (RobotsGroup group : groups) {
            if (group.userAgents.contains(USER_AGENT.toLowerCase())) {
                selectedGroup = group;
                break;
            }
        }

        if (selectedGroup == null) {
            for (RobotsGroup group : groups) {
                if (group.userAgents.contains("*")) {
                    selectedGroup = group;
                    break;
                }
            }
        }

        if (selectedGroup == null) {
            return true;
        }

        if (path == null || path.isBlank()) {
            path = "/";
        }

        /*
         * RFC 9309: longest matching pattern wins; on equal length Allow wins.
         */
        int bestAllowLen = -1;
        for (String allowed : selectedGroup.allowPaths) {
            if (!allowed.isEmpty() && matchesRule(path, allowed)) {
                bestAllowLen = Math.max(bestAllowLen, allowed.length());
            }
        }

        int bestDisallowLen = -1;
        for (String disallowed : selectedGroup.disallowPaths) {
            if (!disallowed.isEmpty() && matchesRule(path, disallowed)) {
                bestDisallowLen = Math.max(bestDisallowLen, disallowed.length());
            }
        }

        if (bestDisallowLen == -1) {
            return true;
        }

        return bestAllowLen >= bestDisallowLen;
    }

    private boolean matchesRule(
            String path,
            String rule
    ) {
        try {
            boolean endAnchored = rule.endsWith("$");
            String core = endAnchored ? rule.substring(0, rule.length() - 1) : rule;

            StringBuilder regex = new StringBuilder("^");
            String[] parts = core.split("\\*", -1);
            for (int i = 0; i < parts.length; i++) {
                if (!parts[i].isEmpty()) {
                    regex.append(Pattern.quote(parts[i]));
                }
                if (i < parts.length - 1) {
                    regex.append(".*");
                }
            }

            if (endAnchored) {
                regex.append("$");
            } else {
                regex.append(".*");
            }

            return Pattern.compile(regex.toString()).matcher(path).matches();
        } catch (Exception e) {
            return false;
        }
    }

    private record CachedRobots(String body, long fetchedAtMs) {
    }

    private static class RobotsGroup {
        private final List<String> userAgents = new ArrayList<>();
        private final List<String> disallowPaths = new ArrayList<>();
        private final List<String> allowPaths = new ArrayList<>();
    }
}
