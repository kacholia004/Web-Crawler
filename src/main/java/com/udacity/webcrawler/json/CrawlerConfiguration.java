package com.udacity.webcrawler.json;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@JsonDeserialize(builder = CrawlerConfiguration.Builder.class)
public final class CrawlerConfiguration {

  private final List<String> startPages;
  private final List<String> ignoredUrls;
  private final List<String> ignoredWords;
  private final int parallelism;
  private final String implementationOverride;
  private final int maxDepth;
  private final int timeoutSeconds;
  private final int popularWordCount;
  private final String profileOutputPath;
  private final String resultPath;

  private CrawlerConfiguration(
      List<String> startPages,
      List<String> ignoredUrls,
      List<String> ignoredWords,
      int parallelism,
      String implementationOverride,
      int maxDepth,
      int timeoutSeconds,
      int popularWordCount,
      String profileOutputPath,
      String resultPath) {
    this.startPages = Collections.unmodifiableList(startPages);
    this.ignoredUrls = Collections.unmodifiableList(ignoredUrls);
    this.ignoredWords = Collections.unmodifiableList(ignoredWords);
    this.parallelism = parallelism;
    this.implementationOverride = Objects.requireNonNull(implementationOverride);
    this.maxDepth = maxDepth;
    this.timeoutSeconds = timeoutSeconds;
    this.popularWordCount = popularWordCount;
    this.profileOutputPath = Objects.requireNonNull(profileOutputPath);
    this.resultPath = Objects.requireNonNull(resultPath);
  }

  public List<String> getStartPages() {
    return startPages;
  }

  public List<String> getIgnoredUrls() {
    return ignoredUrls;
  }

  public List<String> getIgnoredWords() {
    return ignoredWords;
  }

  public int getParallelism() {
    return parallelism;
  }

  public String getImplementationOverride() {
    return implementationOverride;
  }

  public int getMaxDepth() {
    return maxDepth;
  }

  public int getTimeoutSeconds() {
    return timeoutSeconds;
  }

  public int getPopularWordCount() {
    return popularWordCount;
  }

  public String getProfileOutputPath() {
    return profileOutputPath;
  }

  public String getResultPath() {
    return resultPath;
  }

  public static final class Builder {
    private List<String> startPages = new ArrayList<>();
    private List<String> ignoredUrls = new ArrayList<>();
    private List<String> ignoredWords = new ArrayList<>();
    private int parallelism = 1;
    private String implementationOverride = "";
    private int maxDepth = 1;
    private int timeoutSeconds = 1;
    private int popularWordCount = 1;
    private String profileOutputPath = "";
    private String resultPath = "";

    @JsonProperty("startPages")
    public Builder setStartPages(List<String> startPages) {
      this.startPages = Objects.requireNonNull(startPages);
      return this;
    }

    @JsonProperty("ignoredUrls")
    public Builder setIgnoredUrls(List<String> ignoredUrls) {
      this.ignoredUrls = Objects.requireNonNull(ignoredUrls);
      return this;
    }

    @JsonProperty("ignoredWords")
    public Builder setIgnoredWords(List<String> ignoredWords) {
      this.ignoredWords = Objects.requireNonNull(ignoredWords);
      return this;
    }

    @JsonProperty("parallelism")
    public Builder setParallelism(int parallelism) {
      this.parallelism = parallelism;
      return this;
    }

    @JsonProperty("implementationOverride")
    public Builder setImplementationOverride(String implementationOverride) {
      this.implementationOverride = Objects.requireNonNull(implementationOverride);
      return this;
    }

    @JsonProperty("maxDepth")
    public Builder setMaxDepth(int maxDepth) {
      this.maxDepth = maxDepth;
      return this;
    }

    @JsonProperty("timeoutSeconds")
    public Builder setTimeoutSeconds(int timeoutSeconds) {
      this.timeoutSeconds = timeoutSeconds;
      return this;
    }

    @JsonProperty("popularWordCount")
    public Builder setPopularWordCount(int popularWordCount) {
      this.popularWordCount = popularWordCount;
      return this;
    }

    @JsonProperty("profileOutputPath")
    public Builder setProfileOutputPath(String profileOutputPath) {
      this.profileOutputPath = Objects.requireNonNull(profileOutputPath);
      return this;
    }

    @JsonProperty("resultPath")
    public Builder setResultPath(String resultPath) {
      this.resultPath = Objects.requireNonNull(resultPath);
      return this;
    }

    public CrawlerConfiguration build() {
      return new CrawlerConfiguration(
          startPages,
          ignoredUrls,
          ignoredWords,
          parallelism,
          implementationOverride,
          maxDepth,
          timeoutSeconds,
          popularWordCount,
          profileOutputPath,
          resultPath);
    }
  }
}