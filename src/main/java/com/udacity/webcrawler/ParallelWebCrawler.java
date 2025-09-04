package com.udacity.webcrawler;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
import java.util.stream.Collectors;

import javax.inject.Inject;

import com.udacity.webcrawler.json.CrawlResult;
import com.udacity.webcrawler.parser.PageParser;
import com.udacity.webcrawler.parser.PageParserFactory;

final class ParallelWebCrawler implements WebCrawler {

  private final Clock clock;
  private final Duration timeout;
  private final int popularWordCount;
  private final int maxDepth;
  private final PageParserFactory parserFactory;
  private final ForkJoinPool pool;

  @Inject
  ParallelWebCrawler(
      Clock clock,
      @Timeout Duration timeout,
      @PopularWordCount int popularWordCount,
      @MaxDepth int maxDepth,
      PageParserFactory parserFactory,
      @Parallelism int parallelism) {
    this.clock = clock;
    this.timeout = timeout;
    this.popularWordCount = popularWordCount;
    this.maxDepth = maxDepth;
    this.parserFactory = parserFactory;
    this.pool = new ForkJoinPool(parallelism);
  }

  @Override
  public CrawlResult crawl(List<String> startingUrls) {
    Instant deadline = clock.instant().plus(timeout);
    ConcurrentHashMap<String, Integer> wordCounts = new ConcurrentHashMap<>();
    Set<String> visitedUrls = ConcurrentHashMap.newKeySet();

    RecursiveAction mainTask = new RecursiveAction() {
      @Override
      protected void compute() {
        List<CrawlTask> tasks = startingUrls.stream()
                .map(url -> new CrawlTask(url, deadline, maxDepth, wordCounts, visitedUrls))
                .collect(Collectors.toList());
        invokeAll(tasks);
      }
    };

    pool.invoke(mainTask);
    pool.shutdown();

    Map<String, Integer> sortedWordCounts = WordCounts.sort(wordCounts, popularWordCount);

    return new CrawlResult.Builder()
            .setWordCounts(sortedWordCounts)
            .setUrlsVisited(visitedUrls.size())
            .build();
  }

  private class CrawlTask extends RecursiveAction {
    private final String url;
    private final Instant deadline;
    private final int maxDepth;
    private final ConcurrentHashMap<String, Integer> wordCounts;
    private final Set<String> visitedUrls;

    CrawlTask(String url, Instant deadline, int maxDepth,
              ConcurrentHashMap<String, Integer> wordCounts, Set<String> visitedUrls) {
      this.url = url;
      this.deadline = deadline;
      this.maxDepth = maxDepth;
      this.wordCounts = wordCounts;
      this.visitedUrls = visitedUrls;
    }

    @Override
    protected void compute() {
      if (maxDepth < 0) {
        return;
      }
      if (clock.instant().isAfter(deadline) || !visitedUrls.add(url)) {
        return;
      }

      PageParser.Result result;
      try {
        result = parserFactory.get(url).parse();
      } catch (Exception e) {
        e.printStackTrace();
        return;
      }
      for (Map.Entry<String, Integer> entry : result.getWordCounts().entrySet()) {
        wordCounts.merge(entry.getKey(), entry.getValue(), Integer::sum);
      }
      
      List<CrawlTask> subtasks = new ArrayList<>();
      for (String link : result.getLinks()) {
        subtasks.add(new CrawlTask(link, deadline, maxDepth - 1, wordCounts, visitedUrls));
      }
      invokeAll(subtasks);
    }
  }
}