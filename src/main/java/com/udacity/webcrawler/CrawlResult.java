package com.udacity.webcrawler;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;
import java.util.Objects;

public final class CrawlResult {
    private final Map<String, Integer> wordCounts;
    private final int urlsVisited;

    @JsonCreator
    public CrawlResult(@JsonProperty("wordCounts") Map<String, Integer> wordCounts,
                       @JsonProperty("urlsVisited") int urlsVisited) {
        this.wordCounts = Objects.requireNonNull(wordCounts);
        this.urlsVisited = urlsVisited;
    }

    @JsonProperty("wordCounts")
    public Map<String, Integer> getWordCounts() {
        return wordCounts;
    }

    @JsonProperty("urlsVisited")
    public int getUrlsVisited() {
        return urlsVisited;
    }
}
