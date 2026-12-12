package com.jsearch.crawler.service;

import com.jsearch.crawler.model.CrawledPage;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class HtmlParser {

    public CrawledPage parse(
            String url,
            Document document
    ) {

        Elements anchors = document.select("a[href]");
        Set<String> uniqueLinks = new LinkedHashSet<>();

        for (Element anchor : anchors) {
            String absoluteUrl = anchor.absUrl("href");
            if (!absoluteUrl.isBlank()) {
                uniqueLinks.add(absoluteUrl);
            }
        }

        String title = document.title();
        if (title == null || title.isBlank()) {
            Element ogTitle = document.selectFirst("meta[property=og:title]");
            if (ogTitle != null) {
                title = ogTitle.attr("content");
            }
        }
        if (title == null || title.isBlank()) {
            Element h1 = document.selectFirst("h1");
            if (h1 != null) {
                title = h1.text();
            }
        }
        if (title == null || title.isBlank()) {
            title = url;
        }
        if (title.length() > 500) {
            title = title.substring(0, 500);
        }

        String metaDescription = extractMetaDescription(document);

        String bodyText = "";
        if (document.body() != null) {
            Element cleanBody = document.body().clone();
            cleanBody.select("script, style, noscript, template, svg").remove();
            bodyText = cleanBody.text();
        }

        String content;
        if (!metaDescription.isBlank() && !bodyText.isBlank()) {
            content = bodyText.startsWith(metaDescription)
                    ? bodyText
                    : metaDescription + " " + bodyText;
        } else if (!bodyText.isBlank()) {
            content = bodyText;
        } else if (!metaDescription.isBlank()) {
            content = metaDescription;
        } else {
            content = "";
        }

        return new CrawledPage(
                url,
                title.trim(),
                content.trim(),
                new ArrayList<>(uniqueLinks)
        );
    }

    private String extractMetaDescription(Document document) {
        Element metaDesc = document.selectFirst("meta[name=description]");
        if (metaDesc != null && !metaDesc.attr("content").isBlank()) {
            return metaDesc.attr("content").trim();
        }
        Element ogDesc = document.selectFirst("meta[property=og:description]");
        if (ogDesc != null && !ogDesc.attr("content").isBlank()) {
            return ogDesc.attr("content").trim();
        }
        return "";
    }
}
