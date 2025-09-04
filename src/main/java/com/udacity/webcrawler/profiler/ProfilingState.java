package com.udacity.webcrawler.profiler;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

final class ProfilingState {

  private final ConcurrentMap<Class<?>, ConcurrentMap<Method, Duration>> state =
      new ConcurrentHashMap<>();

  void record(Class<?> klass, Method method, Duration duration) {
    Objects.requireNonNull(klass);
    Objects.requireNonNull(method);
    Objects.requireNonNull(duration);
    state.computeIfAbsent(klass, k -> new ConcurrentHashMap<>()).merge(method, duration, Duration::plus);
  }

  void write(Writer writer) throws IOException {
    for (var entry : state.entrySet()) {
      Class<?> klass = entry.getKey();
      var methodMap = entry.getValue();
      for (var methodEntry : methodMap.entrySet()) {
        Method method = methodEntry.getKey();
        Duration duration = methodEntry.getValue();
        writer.write(String.format("%s#%s took %s%n", klass.getName(), method.getName(), format(duration)));
      }
    }
  }

  private static String format(Duration duration) {
    long minutes = duration.toMinutes();
    long seconds = duration.toSecondsPart();
    long millis = duration.toMillisPart();
    return String.format("%dm %ds %dms", minutes, seconds, millis);
  }
}