package com.roommatch;

import com.roommatch.Enums.*;
import java.util.*;

/**
 * Layer 1: hard filters (mutual dealbreakers)
 * Layer 2: weighted compatibility score (each user's own weights, combined with a geometric mean)
 */
public class MatchEngine {

    private static final double SLEEP_TOLERANCE_HOURS = 4.0; // >= 4h apart => 0 score

    // ---------------- Layer 1: hard filters ----------------

    /** Returns empty if the pair is allowed, otherwise the reason it was rejected. */
    public Optional<String> rejectionReason(Profile a, Profile b) {
        if (a.id == b.id) return Optional.of("same person");
        if (!a.city.equalsIgnoreCase(b.city)) return Optional.of("different city");
        if (a.budgetMax < b.budgetMin || b.budgetMax < a.budgetMin) return Optional.of("budgets don't overlap");

        Optional<String> r = oneWay(a, b);
        if (r.isPresent()) return r;
        return oneWay(b, a);
    }

    /** Does 'a' accept 'b'? (dealbreakers from a's point of view) */
    private Optional<String> oneWay(Profile a, Profile b) {
        if (a.genderPref == GenderPref.SAME_ONLY && a.gender != b.gender)
            return Optional.of(a.name + " wants the same gender only");
        if (a.smokingTolerance == Tolerance.NEVER && b.smokes)
            return Optional.of(a.name + " does not accept a smoker");
        if (a.drinkingTolerance == Tolerance.NEVER && b.drinks)
            return Optional.of(a.name + " does not accept a drinker");
        if (a.dietMatch == Importance.DEALBREAKER && a.diet != b.diet)
            return Optional.of(a.name + " needs the same food preference");
        return Optional.empty();
    }

    // ---------------- Layer 2: scoring ----------------

    /** Directional factor scores (0..1) from a's point of view. */
    Map<String, Double> factorScores(Profile a, Profile b) {
        Map<String, Double> s = new LinkedHashMap<>();
        s.put(Weights.SLEEP, (circularCloseness(a.sleepTime, b.sleepTime)
                + circularCloseness(a.wakeTime, b.wakeTime)) / 2.0);
        s.put(Weights.CLEANLINESS, scaleCloseness(a.cleanliness, b.cleanliness));
        s.put(Weights.NOISE, scaleCloseness(a.noiseLevel, b.noiseLevel));
        s.put(Weights.GUESTS, scaleCloseness(a.guestFrequency, b.guestFrequency));
        s.put(Weights.HABITS, (habit(a.smokingTolerance, b.smokes) + habit(a.drinkingTolerance, b.drinks)) / 2.0);
        s.put(Weights.DIET, a.diet == b.diet ? 1.0 : (a.dietMatch == Importance.PREFERRED ? 0.2 : 0.8));
        s.put(Weights.BUDGET, budgetOverlap(a, b));
        s.put(Weights.AREA, areaFit(a, b));
        s.put(Weights.WFH, wfhScore(a.workFromHome, b.workFromHome));
        return s;
    }

    private double weighted(Profile owner, Map<String, Double> scores) {
        double num = 0, den = 0;
        for (var e : scores.entrySet()) {
            double w = owner.weights.get(e.getKey());
            num += w * e.getValue();
            den += w;
        }
        return den == 0 ? 0 : num / den;
    }

    public MatchResult evaluate(Profile a, Profile b) {
        Map<String, Double> ab = factorScores(a, b);
        Map<String, Double> ba = factorScores(b, a);

        // Both people must be happy: geometric mean punishes one-sided matches.
        double score = Math.sqrt(weighted(a, ab) * weighted(b, ba)) * 100.0;

        Map<String, Double> avg = new LinkedHashMap<>();
        for (String f : ab.keySet()) avg.put(f, (ab.get(f) + ba.get(f)) / 2.0);

        return new MatchResult(b, round1(score), avg, reasons(a, b, avg), risks(a, b, avg));
    }

    // ---------------- Public API ----------------

    /** Top-N candidates for the seeker, best first. */
    public List<MatchResult> findMatches(Profile seeker, Collection<Profile> pool, int topN, double minScore) {
        List<MatchResult> out = new ArrayList<>();
        for (Profile p : pool) {
            if (rejectionReason(seeker, p).isPresent()) continue;
            MatchResult r = evaluate(seeker, p);
            if (r.score() >= minScore) out.add(r);
        }
        out.sort(Comparator.comparingDouble(MatchResult::score).reversed());
        return out.size() > topN ? out.subList(0, topN) : out;
    }

    // ---------------- Helpers ----------------

    /** 1 when equal, 0 when >= tolerance hours apart; handles midnight wrap-around. */
    private double circularCloseness(double h1, double h2) {
        double d = Math.abs(h1 - h2) % 24.0;
        d = Math.min(d, 24.0 - d);
        return Math.max(0.0, 1.0 - d / SLEEP_TOLERANCE_HOURS);
    }

    private double scaleCloseness(int x, int y) { return 1.0 - Math.abs(x - y) / 4.0; }

    private double habit(Tolerance tol, boolean partnerHas) {
        if (!partnerHas) return 1.0;
        return switch (tol) {
            case OK -> 1.0;
            case PREFER_NOT -> 0.3;
            case NEVER -> 0.0; // normally filtered out already
        };
    }

    private double budgetOverlap(Profile a, Profile b) {
        double overlap = Math.min(a.budgetMax, b.budgetMax) - Math.max(a.budgetMin, b.budgetMin);
        double minWidth = Math.max(1.0, Math.min(a.budgetMax - a.budgetMin, b.budgetMax - b.budgetMin));
        return Math.max(0.0, Math.min(1.0, overlap / minWidth));
    }

    private double areaFit(Profile a, Profile b) {
        if (a.preferredAreas.isEmpty() || b.preferredAreas.isEmpty()) return 0.6;
        for (String x : a.preferredAreas) if (b.preferredAreas.contains(x)) return 1.0;
        return 0.3;
    }
    private double wfhScore(boolean a, boolean b) {
    if (a && b) return 0.5;    // both at home: always together
    if (!a && !b) return 1.0;  // both out all day: barely meet
    return 0.9;                // one home, one out: easy
}
    // ---------------- Rule-based explanations (an LLM will replace these later) ----------------

    private List<String> reasons(Profile a, Profile b, Map<String, Double> avg) {
        List<String> r = new ArrayList<>();
        if (avg.get(Weights.SLEEP) >= 0.8)
            r.add("Similar daily rhythm: you sleep around " + clock(a.sleepTime) + " and " + clock(b.sleepTime));
        if (avg.get(Weights.CLEANLINESS) >= 0.85) r.add("Similar cleanliness standards");
        if (a.smokes == b.smokes && a.drinks == b.drinks)
            r.add("Same smoking and drinking habits");
        if (a.diet == b.diet) r.add("Same food preference (" + a.diet.name().toLowerCase().replace('_', '-') + ")");
        if (avg.get(Weights.GUESTS) >= 0.85) r.add("Comfortable with a similar level of guests");
        if (avg.get(Weights.AREA) >= 1.0) r.add("You both want the same area");
        return r;
    }

    private List<String> risks(Profile a, Profile b, Map<String, Double> avg) {
        List<String> r = new ArrayList<>();
        if (avg.get(Weights.SLEEP) < 0.5)
            r.add("Sleep mismatch: " + clock(a.sleepTime) + " vs " + clock(b.sleepTime) + " bedtime");
        if (avg.get(Weights.CLEANLINESS) < 0.5) r.add("Cleanliness gap (" + a.cleanliness + " vs " + b.cleanliness + ")");
        if (avg.get(Weights.NOISE) < 0.5) r.add("Different noise levels");
        if (avg.get(Weights.GUESTS) < 0.5) r.add("Different views on guests");
        if (avg.get(Weights.HABITS) < 0.7) r.add("Smoking/drinking habits may clash");
        if (avg.get(Weights.AREA) < 0.5) r.add("Preferred areas don't overlap");
        if (avg.get(Weights.AREA) < 0.5) r.add("Preferred areas don't overlap");
if (a.workFromHome && b.workFromHome)
    r.add("Both work from home, so you will share space all day");

        return r;
    }

    private static String clock(double h) {
        int hh = (int) Math.floor(h) % 24;
        int mm = (int) Math.round((h - Math.floor(h)) * 60);
        if (mm == 60) { hh = (hh + 1) % 24; mm = 0; }
        String ampm = hh >= 12 ? "PM" : "AM";
        int h12 = hh % 12 == 0 ? 12 : hh % 12;
        return String.format("%d:%02d %s", h12, mm, ampm);
    }

    private static double round1(double v) { return Math.round(v * 10.0) / 10.0; }
}
