package com.udacity.webcrawler;

import com.google.inject.AbstractModule;
import com.udacity.webcrawler.json.CrawlerConfiguration;
import com.udacity.webcrawler.parser.JsoupPageParserFactory;
import com.udacity.webcrawler.parser.PageParserFactory;

import java.time.Clock;
import java.time.Duration;

public final class WebCrawlerModule extends AbstractModule {
  private final CrawlerConfiguration config;

  public WebCrawlerModule(CrawlerConfiguration config) {
    this.config = config;
  }

  @Override
  protected void configure() {
    bind(CrawlerConfiguration.class).toInstance(config);
    bind(Clock.class).toInstance(Clock.systemUTC());
    bind(PageParserFactory.class).to(JsoupPageParserFactory.class);

    if (config.getImplementationOverride().isEmpty()) {
      bind(WebCrawler.class).to(ParallelWebCrawler.class);
    } else {
      try {
        Class<? extends WebCrawler> clazz =
            Class.forName(config.getImplementationOverride()).asSubclass(WebCrawler.class);
        bind(WebCrawler.class).to(clazz);
      } catch (ClassNotFoundException | ClassCastException e) {
        throw new RuntimeException("Invalid implementation override", e);
      }
    }
    bind(Duration.class).annotatedWith(Timeout.class).toInstance(Duration.ofSeconds(config.getTimeoutSeconds()));
    bindConstant().annotatedWith(PopularWordCount.class).to(config.getPopularWordCount());
    bindConstant().annotatedWith(Parallelism.class).to(config.getParallelism());
    bindConstant().annotatedWith(MaxDepth.class).to(config.getMaxDepth());
  }
}