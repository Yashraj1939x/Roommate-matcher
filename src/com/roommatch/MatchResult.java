package com.roommatch;

import java.util.List;
import java.util.Map;

/** Outcome of comparing a seeker with one candidate. */
public record MatchResult(
        Profile candidate,
        double score,                       // 0..100
        Map<String, Double> factorScores,   // factor -> 0..1 (average of both directions)
        List<String> reasons,               // why it's a good match
        List<String> risks) {               // likely friction points

    public String label() {
        if (score >= 85) return "Excellent";
        if (score >= 70) return "Good";
        if (score >= 55) return "Fair";
        return "Risky";
    }
}
