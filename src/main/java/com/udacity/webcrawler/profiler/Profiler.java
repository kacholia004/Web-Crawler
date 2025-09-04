package com.udacity.webcrawler.profiler;

import java.io.IOException;
import java.io.Writer;

public interface Profiler {
  <T> T create(Class<T> klass, T delegate);
  void writeData(Writer writer) throws IOException;
}