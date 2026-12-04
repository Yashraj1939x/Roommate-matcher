package com.roommatch;

/** Small shared enums for the profile model. */
public final class Enums {
    private Enums() {}

    public enum Gender { MALE, FEMALE, OTHER }

    /** Who the user is willing to share with. */
    public enum GenderPref { ANY, SAME_ONLY }

    public enum Diet { VEG, EGG, NON_VEG }

    /** How the user feels about a partner having a habit (smoking / drinking). */
    public enum Tolerance {
        OK,          // doesn't matter
        PREFER_NOT,  // soft penalty
        NEVER        // dealbreaker: candidate is removed
    }

    /** How strongly the user wants a partner with the SAME value (e.g. same diet). */
    public enum Importance { DEALBREAKER, PREFERRED, DONT_CARE }
}
