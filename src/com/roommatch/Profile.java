package com.roommatch;

import com.roommatch.Enums.*;
import java.util.Set;

/** A user's own details + what they want in a roommate. Built with the Builder. */
public class Profile {
    // identity & basics
    public final int id;
    public final String name;
    public final int age;
    public final Gender gender;
    public final String city;
    public final Set<String> preferredAreas;
    public final int budgetMin;   // monthly rent range, INR
    public final int budgetMax;

    // daily rhythm (24h decimal, e.g. 23.5 = 11:30 PM)
    public final double sleepTime;
    public final double wakeTime;

    // own habits
    public final boolean smokes;
    public final boolean drinks;
    public final Diet diet;
    public final int cleanliness;     // 1 (relaxed) .. 5 (spotless)
    public final int noiseLevel;      // 1 (silent) .. 5 (loud / music / gaming)
    public final int guestFrequency;  // 1 (never) .. 5 (very often)
    public final boolean workFromHome;

    // what they want from a partner
    public final GenderPref genderPref;
    public final Tolerance smokingTolerance;
    public final Tolerance drinkingTolerance;
    public final Importance dietMatch;

    public final Weights weights;
    public final String about;  // free text (used later for embeddings)

    private Profile(Builder b) {
        this.id = b.id; this.name = b.name; this.age = b.age; this.gender = b.gender;
        this.city = b.city; this.preferredAreas = Set.copyOf(b.preferredAreas);
        this.budgetMin = b.budgetMin; this.budgetMax = b.budgetMax;
        this.sleepTime = b.sleepTime; this.wakeTime = b.wakeTime;
        this.smokes = b.smokes; this.drinks = b.drinks; this.diet = b.diet;
        this.cleanliness = b.cleanliness; this.noiseLevel = b.noiseLevel;
        this.guestFrequency = b.guestFrequency;
        this.genderPref = b.genderPref; this.smokingTolerance = b.smokingTolerance;
        this.drinkingTolerance = b.drinkingTolerance; this.dietMatch = b.dietMatch;
        this.weights = b.weights; this.about = b.about;
        this.workFromHome = b.workFromHome;
    }

    public static Builder builder(int id, String name) { return new Builder(id, name); }

    public static class Builder {
        private final int id; private final String name;
        private int age = 25; private Gender gender = Gender.MALE;
        private String city = "Pune"; private Set<String> preferredAreas = Set.of();
        private int budgetMin = 5000, budgetMax = 15000;
        private double sleepTime = 23.0, wakeTime = 7.0;
        private boolean smokes, drinks; private Diet diet = Diet.VEG;
        private int cleanliness = 3, noiseLevel = 3, guestFrequency = 3;
        private GenderPref genderPref = GenderPref.SAME_ONLY;
        private Tolerance smokingTolerance = Tolerance.PREFER_NOT;
        private Tolerance drinkingTolerance = Tolerance.OK;
        private Importance dietMatch = Importance.DONT_CARE;
        private Weights weights = new Weights();
        private String about = "";
        private boolean workFromHome;

        private Builder(int id, String name) { this.id = id; this.name = name; }

        public Builder age(int v) { age = v; return this; }
        public Builder gender(Gender v) { gender = v; return this; }
        public Builder city(String v) { city = v; return this; }
        public Builder areas(String... v) { preferredAreas = new java.util.HashSet<>(java.util.Arrays.asList(v)); return this; }
        public Builder budget(int min, int max) { budgetMin = min; budgetMax = max; return this; }
        public Builder sleep(double sleep, double wake) { sleepTime = sleep; wakeTime = wake; return this; }
        public Builder smokes(boolean v) { smokes = v; return this; }
        public Builder workFromHome(boolean v) { workFromHome = v; return this; }
        public Builder drinks(boolean v) { drinks = v; return this; }
        public Builder diet(Diet v) { diet = v; return this; }
        public Builder cleanliness(int v) { cleanliness = check(v); return this; }
        public Builder noise(int v) { noiseLevel = check(v); return this; }
        public Builder guests(int v) { guestFrequency = check(v); return this; }
        public Builder genderPref(GenderPref v) { genderPref = v; return this; }
        public Builder smokingTolerance(Tolerance v) { smokingTolerance = v; return this; }
        public Builder drinkingTolerance(Tolerance v) { drinkingTolerance = v; return this; }
        public Builder dietMatch(Importance v) { dietMatch = v; return this; }
        public Builder weights(Weights v) { weights = v; return this; }
        public Builder about(String v) { about = v; return this; }

        public Profile build() {
            if (budgetMin > budgetMax) throw new IllegalArgumentException("budgetMin > budgetMax");
            return new Profile(this);
        }
        private static int check(int v) {
            if (v < 1 || v > 5) throw new IllegalArgumentException("Scale is 1..5");
            return v;
        }
    }

    @Override public String toString() { return name + " (#" + id + ")"; }
}
