package com.example.chatbot.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameNameMatcherTest {

    @Test
    void matchesCommonTypoToCatalogTitle() {
        assertEquals("GTA 6", GameNameMatcher.bestMatch("TA6", List.of("GTA 6", "Grand Theft Auto V")).orElseThrow());
    }

    @Test
    void doesNotMatchUnrelatedTitles() {
        assertTrue(GameNameMatcher.bestMatch("flight simulator", List.of("GTA 6", "Cyberpunk 2077")).isEmpty());
    }
}
