package com.udacity.webcrawler.parser;

import com.udacity.webcrawler.MaxDepth;
import com.udacity.webcrawler.Timeout;
import com.udacity.webcrawler.json.CrawlerConfiguration;

import javax.inject.Inject;
import java.time.Duration;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class JsoupPageParserFactory implements PageParserFactory {
  private final Duration timeout;
  private final List<Pattern> ignoredUrls;
  private final List<Pattern> ignoredWords;
  private final int maxDepth;

  @Inject
  public JsoupPageParserFactory(CrawlerConfiguration crawlerConfiguration) {
    this.timeout = Duration.ofSeconds(crawlerConfiguration.getTimeoutSeconds());
    this.ignoredUrls = crawlerConfiguration.getIgnoredUrls().stream()
            .map(Pattern::compile)
            .collect(Collectors.toList());
    this.ignoredWords = crawlerConfiguration.getIgnoredWords().stream()
            .map(Pattern::compile)
            .collect(Collectors.toList());
    this.maxDepth = crawlerConfiguration.getMaxDepth();
  }

  @Override
  public PageParser get(String url) {
    return new JsoupPageParser.Builder(Collections.synchronizedSet(new HashSet<>()))
            .setUrl(url)
            .setTimeout(timeout)
            .addIgnoredUrls(ignoredUrls.stream().map(Pattern::pattern).collect(Collectors.toList()))
            .addIgnoredWords(ignoredWords.stream().map(Pattern::pattern).collect(Collectors.toList()))
            .build();
  }
}