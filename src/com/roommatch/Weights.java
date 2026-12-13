package com.roommatch;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Per-user importance of each compatibility factor (0..10).
 * Lets every user decide what matters most to them.
 */
public class Weights {
    public static final String SLEEP = "Sleep schedule";
    public static final String CLEANLINESS = "Cleanliness";
    public static final String NOISE = "Noise level";
    public static final String GUESTS = "Guests";
    public static final String HABITS = "Smoking/Drinking";
    public static final String DIET = "Food preference";
    public static final String BUDGET = "Budget";
    public static final String AREA = "Area";
    public static final String WFH = "Work from home";

    private final Map<String, Double> w = new LinkedHashMap<>();

    public Weights() {
        w.put(SLEEP, 8.0);
        w.put(CLEANLINESS, 7.0);
        w.put(NOISE, 5.0);
        w.put(GUESTS, 5.0);
        w.put(HABITS, 6.0);
        w.put(DIET, 3.0);
        w.put(BUDGET, 6.0);
        w.put(AREA, 4.0);
        w.put(AREA, 4.0);
        w.put(WFH,4.0);
    }

    public Weights set(String factor, double value) {
        if (!w.containsKey(factor)) throw new IllegalArgumentException("Unknown factor: " + factor);
        if (value < 0 || value > 10) throw new IllegalArgumentException("Weight must be 0..10");
        w.put(factor, value);
        return this;
    }

    public double get(String factor) { return w.get(factor); }

    public Map<String, Double> asMap() { return Map.copyOf(w); }
}
