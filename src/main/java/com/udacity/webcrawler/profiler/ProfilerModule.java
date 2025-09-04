package com.udacity.webcrawler.profiler;

import com.google.inject.AbstractModule;

public final class ProfilerModule extends AbstractModule {
  @Override
  protected void configure() {
    bind(Profiler.class).to(ProfilerImpl.class);
  }
}