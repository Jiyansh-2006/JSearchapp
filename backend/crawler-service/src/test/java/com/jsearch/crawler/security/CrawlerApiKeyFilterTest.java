package com.jsearch.crawler.security;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrawlerApiKeyFilterTest {

    @Test
    void rejectsCrawlerRequestsWithoutAValidKey() throws Exception {
        CrawlerApiKeyFilter filter = new CrawlerApiKeyFilter("expected-key");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/v1/crawl/jobs");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean();
        FilterChain chain = (req, res) -> chainCalled.set(true);

        filter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        assertFalse(chainCalled.get());
    }

    @Test
    void allowsRequestsWithTheConfiguredKey() throws Exception {
        CrawlerApiKeyFilter filter = new CrawlerApiKeyFilter("expected-key");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/v1/crawl/jobs");
        request.addHeader("X-API-Key", "expected-key");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean();
        FilterChain chain = (req, res) -> chainCalled.set(true);

        filter.doFilter(request, response, chain);

        assertTrue(chainCalled.get());
    }

    @Test
    void leavesTheCrawlerStatusEndpointPublic() throws Exception {
        CrawlerApiKeyFilter filter = new CrawlerApiKeyFilter("");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/v1/crawl/status");
        request.setServletPath("/v1/crawl/status");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean();
        FilterChain chain = (req, res) -> chainCalled.set(true);

        filter.doFilter(request, response, chain);

        assertTrue(chainCalled.get());
    }

    @Test
    void leavesActuatorHealthEndpointPublic() throws Exception {
        CrawlerApiKeyFilter filter = new CrawlerApiKeyFilter("");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/actuator/health");
        request.setServletPath("/actuator/health");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean();
        FilterChain chain = (req, res) -> chainCalled.set(true);

        filter.doFilter(request, response, chain);

        assertTrue(chainCalled.get());
    }

    @Test
    void failsClosedWhenTheKeyIsNotConfigured() throws Exception {
        CrawlerApiKeyFilter filter = new CrawlerApiKeyFilter("");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/v1/crawl/jobs");
        request.addHeader("X-API-Key", "some-key");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean();
        FilterChain chain = (req, res) -> chainCalled.set(true);

        filter.doFilter(request, response, chain);

        assertEquals(503, response.getStatus());
        assertFalse(chainCalled.get());
    }
}
