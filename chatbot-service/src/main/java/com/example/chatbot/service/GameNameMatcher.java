package com.example.chatbot.service;

import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;

final class GameNameMatcher {

    private GameNameMatcher() {
    }

    static Optional<String> bestMatch(String query, Collection<String> candidates) {
        String normalizedQuery = normalize(query);
        if (normalizedQuery.isEmpty()) {
            return Optional.empty();
        }

        return candidates.stream()
                .filter(name -> distance(normalizedQuery, normalize(name))
                        <= Math.max(1, (int) (Math.max(normalizedQuery.length(), normalize(name).length()) * 0.35)))
                .min(Comparator.comparingInt(name -> distance(normalizedQuery, normalize(name))));
    }

    static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private static int distance(String left, String right) {
        int[] previous = new int[right.length() + 1];
        int[] current = new int[right.length() + 1];
        for (int j = 0; j <= right.length(); j++) {
            previous[j] = j;
        }
        for (int i = 1; i <= left.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= right.length(); j++) {
                int substitution = previous[j - 1] + (left.charAt(i - 1) == right.charAt(j - 1) ? 0 : 1);
                current[j] = Math.min(Math.min(previous[j] + 1, current[j - 1] + 1), substitution);
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[right.length()];
    }
}
