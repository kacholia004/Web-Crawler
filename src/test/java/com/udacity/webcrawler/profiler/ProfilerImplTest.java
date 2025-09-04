package com.udacity.webcrawler.profiler;

import java.io.IOException;
import java.io.StringWriter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

public class ProfilerImplTest {

    private final Clock clock = Clock.fixed(Instant.EPOCH, ZoneId.of("UTC"));

    private interface ProfiledInterface {
        @Profiled
        void profiledMethod();

        void unprofiledMethod();

        @Profiled
        void profiledMethodWithException() throws IOException;
    }

    private static final class ProfiledImpl implements ProfiledInterface {
        @Override
        public void profiledMethod() {
        }

        @Override
        public void unprofiledMethod() {
        }

        @Override
        public void profiledMethodWithException() throws IOException {
            throw new IOException("expected exception");
        }
    }

    @Test
    public void test() throws IOException {
        Profiler profiler = new ProfilerImpl(clock);
        ProfiledInterface obj = profiler.create(ProfiledInterface.class, new ProfiledImpl());

        obj.profiledMethod();
        obj.unprofiledMethod();
        assertThrows(IOException.class, obj::profiledMethodWithException);

        StringWriter writer = new StringWriter();
        profiler.writeData(writer);

        String actual = writer.toString();

        String profiledMethodString = "com.udacity.webcrawler.profiler.ProfilerImplTest$ProfiledImpl#profiledMethod took 0m 0s 0ms";
        String profiledExceptionString = "com.udacity.webcrawler.profiler.ProfilerImplTest$ProfiledImpl#profiledMethodWithException took 0m 0s 0ms";

        assertThat(actual).contains(profiledMethodString);
        assertThat(actual).contains(profiledExceptionString);
        assertThat(actual).doesNotContain("unprofiledMethod");
    }
}