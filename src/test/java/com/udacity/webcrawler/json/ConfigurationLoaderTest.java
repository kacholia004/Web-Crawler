package com.udacity.webcrawler.json;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.common.truth.Truth;

public final class ConfigurationLoaderTest {

    @TempDir
    private Path tempDir;

    @Test
    public void load() throws IOException {
        String json =
                "{\"startPages\":[\"https://google.com\",\"https://udacity.com\"],"
                        + "\"ignoredUrls\":[\".*\\\\.css\"],\"ignoredWords\":[\"a\",\"an\",\"the\"],"
                        + "\"parallelism\":4,\"implementationOverride\":\"com.udacity.webcrawler.ParallelWebCrawler\","
                        + "\"maxDepth\":10,\"timeoutSeconds\":7,\"popularWordCount\":3,"
                        + "\"profileOutputPath\":\"profile.txt\",\"resultPath\":\"result.json\"}";
        Path config = tempDir.resolve("config.json");
        Files.writeString(config, json);

        CrawlerConfiguration configuration = new ConfigurationLoader(config).load();
        Truth.assertThat(configuration.getStartPages()).containsExactly("https://google.com", "https://udacity.com");
        Truth.assertThat(configuration.getIgnoredUrls()).containsExactly(".*\\.css");
        Truth.assertThat(configuration.getIgnoredWords()).containsExactly("a", "an", "the");
        Truth.assertThat(configuration.getParallelism()).isEqualTo(4);
        Truth.assertThat(configuration.getImplementationOverride()).isEqualTo("com.udacity.webcrawler.ParallelWebCrawler");
        Truth.assertThat(configuration.getMaxDepth()).isEqualTo(10);
        Truth.assertThat(configuration.getTimeoutSeconds()).isEqualTo(7);
        Truth.assertThat(configuration.getPopularWordCount()).isEqualTo(3);
        Truth.assertThat(configuration.getProfileOutputPath()).isEqualTo("profile.txt");
        Truth.assertThat(configuration.getResultPath()).isEqualTo("result.json");
    }

    @Test
    public void read() throws IOException {
        String json =
                "{\"startPages\":[\"https://google.com\",\"https://udacity.com\"],"
                        + "\"ignoredUrls\":[\".*\\\\.css\"],\"ignoredWords\":[\"a\",\"an\",\"the\"],"
                        + "\"parallelism\":4,\"implementationOverride\":\"com.udacity.webcrawler.ParallelWebCrawler\","
                        + "\"maxDepth\":10,\"timeoutSeconds\":7,\"popularWordCount\":3,"
                        + "\"profileOutputPath\":\"profile.txt\",\"resultPath\":\"result.json\"}";
        CrawlerConfiguration configuration = ConfigurationLoader.read(new StringReader(json));
        Truth.assertThat(configuration.getStartPages()).containsExactly("https://google.com", "https://udacity.com");
        Truth.assertThat(configuration.getIgnoredUrls()).containsExactly(".*\\.css");
        Truth.assertThat(configuration.getIgnoredWords()).containsExactly("a", "an", "the");
        Truth.assertThat(configuration.getParallelism()).isEqualTo(4);
        Truth.assertThat(configuration.getImplementationOverride()).isEqualTo("com.udacity.webcrawler.ParallelWebCrawler");
        Truth.assertThat(configuration.getMaxDepth()).isEqualTo(10);
        Truth.assertThat(configuration.getTimeoutSeconds()).isEqualTo(7);
        Truth.assertThat(configuration.getPopularWordCount()).isEqualTo(3);
        Truth.assertThat(configuration.getProfileOutputPath()).isEqualTo("profile.txt");
        Truth.assertThat(configuration.getResultPath()).isEqualTo("result.json");
    }
}