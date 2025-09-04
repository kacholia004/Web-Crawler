package com.udacity.webcrawler;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.google.common.truth.Truth;

public final class WordCountsTest {

    @Test
    public void testSorting() {
        Map<String, Integer> unsorted = new LinkedHashMap<>();
        unsorted.put("gamma", 5);     // 3rd
        unsorted.put("alpha", 10);    // 1st
        unsorted.put("beta", 5);      // 4th (shorter than gamma)
        unsorted.put("epsilon", 5);   // 2nd (longer than gamma)
        unsorted.put("zeta", 1);      // 5th

        Map<String, Integer> sorted = WordCounts.sort(unsorted, 5);

        Truth.assertThat(sorted)
                .containsExactly("alpha", 10, "epsilon", 5, "gamma", 5, "beta", 5, "zeta", 1)
                .inOrder();
    }

    @Test
    public void testSortingWithLimit() {
        Map<String, Integer> unsorted = new LinkedHashMap<>();
        unsorted.put("gamma", 5);
        unsorted.put("alpha", 10);
        unsorted.put("beta", 5);
        unsorted.put("epsilon", 5);
        unsorted.put("zeta", 1);

        Map<String, Integer> sorted = WordCounts.sort(unsorted, 3);

        Truth.assertThat(sorted).containsExactly("alpha", 10, "epsilon", 5, "gamma", 5).inOrder();
    }
}