package com.udacity.webcrawler.parser;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public interface PageParser {

  Result parse();

  final class Result {
    private final boolean isNew;
    private final int urlsVisited;
    private final Map<String, Integer> wordCounts;
    private final List<String> links;

    public Result(
        boolean isNew,
        int urlsVisited,
        Map<String, Integer> wordCounts,
        List<String> links) {
      this.isNew = isNew;
      this.urlsVisited = urlsVisited;
      this.wordCounts = Objects.requireNonNull(wordCounts);
      this.links = Objects.requireNonNull(links);
    }

    public boolean isNew() {
      return isNew;
    }

    public int getUrlsVisited() {
      return urlsVisited;
    }

    public Map<String, Integer> getWordCounts() {
      return wordCounts;
    }

    public List<String> getLinks() {
      return links;
    }
  }
}