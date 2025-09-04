package com.udacity.webcrawler.json;

import java.io.IOException;
import java.io.StringWriter;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.google.common.truth.Truth;

public final class CrawlResultWriterTest {
    @Test
    public void write() throws IOException {
        Map<String, Integer> wordCounts = new LinkedHashMap<>();
        wordCounts.put("foo", 1);
        wordCounts.put("bar", 2);

        CrawlResult result =
                new CrawlResult.Builder()
                        .setUrlsVisited(5)
                        .setWordCounts(wordCounts)
                        .build();
        StringWriter writer = new StringWriter();
        new CrawlResultWriter(result).write(writer);

        Truth.assertThat(writer.toString()).isEqualTo("{\"urlsVisited\":5,\"wordCounts\":{\"foo\":1,\"bar\":2}}");
    }
}