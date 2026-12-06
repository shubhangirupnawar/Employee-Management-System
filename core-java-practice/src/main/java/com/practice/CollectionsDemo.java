package com.practice;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Practical List, Set, and Map operations.
 */
public final class CollectionsDemo {

    private CollectionsDemo() {
    }

    public static List<String> deduplicatePreservingOrder(List<String> items) {
        Set<String> unique = new LinkedHashSet<>(items);
        return new ArrayList<>(unique);
    }

    public static Map<String, Integer> wordFrequency(List<String> words) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String word : words) {
            counts.merge(word.toLowerCase(), 1, Integer::sum);
        }
        return counts;
    }
}
