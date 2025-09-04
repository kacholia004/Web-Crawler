package com.udacity.webcrawler.parser;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

final class JsoupPageParser implements PageParser {

  private final List<Pattern> ignoredUrls;
  private final List<Pattern> ignoredWords;
  private final String url;
  private final Duration timeout;
  private final Set<String> visitedUrls;
  private final Map<String, Integer> wordCounts = new HashMap<>();
  private final List<String> links = new ArrayList<>();

  private JsoupPageParser(
      String url,
      Duration timeout,
      List<Pattern> ignoredUrls,
      List<Pattern> ignoredWords,
      Set<String> visitedUrls) {
    this.url = Objects.requireNonNull(url);
    this.timeout = Objects.requireNonNull(timeout);
    this.ignoredUrls = Objects.requireNonNull(ignoredUrls);
    this.ignoredWords = Objects.requireNonNull(ignoredWords);
    this.visitedUrls = Objects.requireNonNull(visitedUrls);
  }

  @Override
  public Result parse() {
    if (visitedUrls.contains(url)) {
      return new Result(false, ConcurrentHashMap.newKeySet().size(), new HashMap<>(), new ArrayList<>());
    }
    Instant deadline = Instant.now().plus(timeout);
    try {
      Document document = Jsoup.connect(url).timeout((int) timeout.toMillis()).get();
      for (Element link : document.select("a[href]")) {
        String absoluteUrl = link.absUrl("href");
        if (isValidLink(absoluteUrl)) {
          links.add(absoluteUrl);
        }
      }
      String text = document.body().text();
      List<String> words = Arrays.asList(text.split("\\s+"));
      for (String word : words) {
        String cleanedWord = word.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (isValidWord(cleanedWord)) {
          wordCounts.merge(cleanedWord, 1, Integer::sum);
        }
      }
    } catch (Exception e) {
    }
    return new Result(true, visitedUrls.size(), wordCounts, links);
  }

  private boolean isValidLink(String link) {
    return !ignoredUrls.stream().anyMatch(pattern -> pattern.matcher(link).matches());
  }

  private boolean isValidWord(String word) {
    return !word.isEmpty() && ignoredWords.stream().noneMatch(p -> p.matcher(word).matches());
  }

  static final class Builder {
    private final Set<String> visitedUrls;
    private String url;
    private Duration timeout;
    private final List<Pattern> ignoredUrls = new ArrayList<>();
    private final List<Pattern> ignoredWords = new ArrayList<>();

    Builder(Set<String> visitedUrls) {
      this.visitedUrls = Objects.requireNonNull(visitedUrls);
    }

    Builder setUrl(String url) {
      this.url = Objects.requireNonNull(url);
      return this;
    }

    Builder setTimeout(Duration timeout) {
      this.timeout = Objects.requireNonNull(timeout);
      return this;
    }

    Builder addIgnoredUrls(List<String> regexes) {
      this.ignoredUrls.addAll(
          regexes.stream().map(Pattern::compile).collect(Collectors.toList()));
      return this;
    }

    Builder addIgnoredWords(List<String> regexes) {
      this.ignoredWords.addAll(
          regexes.stream().map(Pattern::compile).collect(Collectors.toList()));
      return this;
    }

    JsoupPageParser build() {
      return new JsoupPageParser(url, timeout, ignoredUrls, ignoredWords, new HashSet<>(visitedUrls));
    }
  }
}