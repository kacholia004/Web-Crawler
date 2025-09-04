package com.udacity.webcrawler;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.truth.Truth;
import com.udacity.webcrawler.json.CrawlResult;
import com.udacity.webcrawler.parser.PageParser;

public final class WebCrawlerTest {
    private static final Clock CLOCK = Clock.systemUTC();
    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private static final int WORD_COUNT = 3;

    private static final String PAGE_A = "http://example.com/a.html";
    private static final String PAGE_B = "http://example.com/b.html";
    private static final String PAGE_C = "http://example.com/c.html";
    private static final String PAGE_D = "http://example.com/d.html";

    private static final PageParser.Result RESULT_A =
            new PageParser.Result(true, 0, Map.of("foo", 1, "bar", 1), List.of(PAGE_B, PAGE_C));
    private static final PageParser.Result RESULT_B =
            new PageParser.Result(true, 0, Map.of("foo", 1, "baz", 1), List.of(PAGE_D));
    private static final PageParser.Result RESULT_C =
            new PageParser.Result(true, 0, Map.of("foo", 1, "quux", 1), List.of());
    private static final PageParser.Result RESULT_D =
            new PageParser.Result(true, 0, Map.of(), List.of());

    private static final Map<String, PageParser.Result> PAGES =
            Map.of(PAGE_A, RESULT_A, PAGE_B, RESULT_B, PAGE_C, RESULT_C, PAGE_D, RESULT_D);

    private static final com.udacity.webcrawler.parser.PageParserFactory MOCK_FACTORY = url -> () -> PAGES.get(url);

    private static Stream<Arguments> crawlers() {
        // Test with a starting depth of 2
        return Stream.of(
                Arguments.of(new SequentialWebCrawler(CLOCK, MOCK_FACTORY, TIMEOUT, WORD_COUNT, 2)),
                Arguments.of(new ParallelWebCrawler(CLOCK, TIMEOUT, WORD_COUNT, 2, MOCK_FACTORY, 2)));
    }

    @ParameterizedTest
    @MethodSource("crawlers")
    public void basicCrawl(WebCrawler crawler) {
        CrawlResult result = crawler.crawl(List.of(PAGE_A));
        Truth.assertThat(result.getUrlsVisited()).isEqualTo(4);
        Truth.assertThat(result.getWordCounts()).containsExactly("foo", 3, "quux", 1, "bar", 1).inOrder();
    }

    @ParameterizedTest
    @MethodSource("crawlers")
    public void maxDepth(WebCrawler crawler) {
        crawler =
                crawler instanceof SequentialWebCrawler
                        ? new SequentialWebCrawler(CLOCK, MOCK_FACTORY, TIMEOUT, WORD_COUNT, 1)
                        : new ParallelWebCrawler(CLOCK, TIMEOUT, WORD_COUNT, 1, MOCK_FACTORY, 2);

        CrawlResult result = crawler.crawl(List.of(PAGE_A));
        Truth.assertThat(result.getUrlsVisited()).isEqualTo(3);
        Truth.assertThat(result.getWordCounts()).containsExactly("foo", 3, "quux", 1, "bar", 1).inOrder();
    }

    @ParameterizedTest
    @MethodSource("crawlers")
    public void timeout(WebCrawler crawler) {
        Clock clock = new TickingClock(Instant.now(), Duration.ofSeconds(5));
        Duration shortTimeout = Duration.ofSeconds(5);

        crawler =
                crawler instanceof SequentialWebCrawler
                        ? new SequentialWebCrawler(clock, MOCK_FACTORY, shortTimeout, WORD_COUNT, 2)
                        : new ParallelWebCrawler(clock, shortTimeout, WORD_COUNT, 2, MOCK_FACTORY, 2);

        CrawlResult result = crawler.crawl(List.of(PAGE_A));
        Truth.assertThat(result.getUrlsVisited()).isEqualTo(1);
    }

    private static final class TickingClock extends Clock {
        private Instant instant;
        private final Duration tick;

        TickingClock(Instant start, Duration tick) {
            this.instant = start;
            this.tick = tick;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override
        public java.time.ZoneId getZone() { return java.time.ZoneId.systemDefault(); }
        @Override
        public Instant instant() {
            Instant current = instant;
            instant = instant.plus(tick);
            return current;
        }
    }
}