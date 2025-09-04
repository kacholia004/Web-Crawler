# Udacity Parallel Web Crawler (From Scratch)

This project implements both sequential and parallel web crawlers in Java 17, with JSON configuration, functional word counting, and a dynamic-proxy-based profiler.

## Build
```bash
mvn package
```

## Run (parallel)
```bash
java -cp target/udacity-webcrawler-1.0.jar com.udacity.webcrawler.main.WebCrawlerMain src/main/config/sample_config.json
```

## Run (sequential / legacy)
```bash
java -cp target/udacity-webcrawler-1.0.jar com.udacity.webcrawler.main.WebCrawlerMain src/main/config/sample_config_sequential.json
```
