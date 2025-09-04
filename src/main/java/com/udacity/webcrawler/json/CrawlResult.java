package com.udacity.webcrawler.json;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public final class CrawlResult {
  private final int urlsVisited;
  private final Map<String, Integer> wordCounts;

  private CrawlResult(int urlsVisited, Map<String, Integer> wordCounts) {
    this.urlsVisited = urlsVisited;
    this.wordCounts = Collections.unmodifiableMap(wordCounts);
  }

  @JsonProperty("urlsVisited")
  public int getUrlsVisited() {
    return urlsVisited;
  }

  @JsonProperty("wordCounts")
  public Map<String, Integer> getWordCounts() {
    return wordCounts;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CrawlResult that = (CrawlResult) o;
    return urlsVisited == that.urlsVisited && Objects.equals(wordCounts, that.wordCounts);
  }

  @Override
  public int hashCode() {
    return Objects.hash(urlsVisited, wordCounts);
  }

  public static final class Builder {
    private int urlsVisited = 0;
    private Map<String, Integer> wordCounts = Collections.emptyMap();

    public Builder setUrlsVisited(int urlsVisited) {
      this.urlsVisited = urlsVisited;
      return this;
    }

    public Builder setWordCounts(Map<String, Integer> wordCounts) {
      this.wordCounts = Objects.requireNonNull(wordCounts);
      return this;
    }

    public CrawlResult build() {
      return new CrawlResult(urlsVisited, wordCounts);
    }
  }
}