package com.roommatch;

import com.roommatch.Enums.*;
import java.util.*;

/** Generates fake but plausible users so the engine can be tested before real users exist. */
public class SyntheticData {

    private static final String[] FIRST = {"Aarav","Vivaan","Aditya","Rohan","Kabir","Arjun","Ishaan","Rahul","Karan","Neel",
            "Ananya","Diya","Isha","Meera","Priya","Riya","Saanvi","Sneha","Tanya","Kavya"};
    private static final String[] LAST = {"Sharma","Patil","Kulkarni","Iyer","Reddy","Nair","Gupta","Joshi","Mehta","Singh"};
    private static final Map<String, String[]> AREAS = Map.of(
            "Pune", new String[]{"Kothrud", "Baner", "Hinjewadi", "Viman Nagar", "Wakad"},
            "Bengaluru", new String[]{"Koramangala", "HSR Layout", "Whitefield", "Indiranagar"});
    private static final String[] CITIES = {"Pune", "Pune", "Pune", "Bengaluru"}; // skewed to Pune

    public static List<Profile> generate(int n, long seed) {
        Random rnd = new Random(seed);
        List<Profile> list = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            Gender g = rnd.nextDouble() < 0.5 ? Gender.MALE : Gender.FEMALE;
            String name = FIRST[rnd.nextInt(FIRST.length)] + " " + LAST[rnd.nextInt(LAST.length)];
            String city = CITIES[rnd.nextInt(CITIES.length)];
            String[] cityAreas = AREAS.get(city);

            // night owls vs early birds
            boolean owl = rnd.nextDouble() < 0.4;
            double sleep = owl ? 0.5 + rnd.nextInt(5) * 0.5 : 22.0 + rnd.nextInt(4) * 0.5;
            double wake = owl ? 8.5 + rnd.nextInt(5) * 0.5 : 5.5 + rnd.nextInt(5) * 0.5;

            int budgetLow = 4000 + rnd.nextInt(8) * 1000;
            Tolerance smokeTol = pick(rnd, new double[]{0.3, 0.3, 0.4}, Tolerance.OK, Tolerance.PREFER_NOT, Tolerance.NEVER);
            Tolerance drinkTol = pick(rnd, new double[]{0.5, 0.3, 0.2}, Tolerance.OK, Tolerance.PREFER_NOT, Tolerance.NEVER);

            list.add(Profile.builder(i, name)
                    .age(20 + rnd.nextInt(14)).gender(g).city(city)
                    .areas(cityAreas[rnd.nextInt(cityAreas.length)], cityAreas[rnd.nextInt(cityAreas.length)])
                    .budget(budgetLow, budgetLow + 3000 + rnd.nextInt(5) * 1000)
                    .sleep(sleep, wake)
                    .smokes(rnd.nextDouble() < 0.15).drinks(rnd.nextDouble() < 0.35)
                    .diet(pick(rnd, new double[]{0.45, 0.15, 0.40}, Diet.VEG, Diet.EGG, Diet.NON_VEG))
                    .cleanliness(1 + rnd.nextInt(5)).noise(1 + rnd.nextInt(5)).guests(1 + rnd.nextInt(5))
                    .genderPref(rnd.nextDouble() < 0.7 ? GenderPref.SAME_ONLY : GenderPref.ANY)
                    .smokingTolerance(smokeTol).drinkingTolerance(drinkTol)
                    .dietMatch(pick(rnd, new double[]{0.6, 0.25, 0.15}, Importance.DONT_CARE, Importance.PREFERRED, Importance.DEALBREAKER))
                    .build());
        }
        return list;
    }

    @SafeVarargs
    private static <T> T pick(Random rnd, double[] probs, T... values) {
        double r = rnd.nextDouble(), cum = 0;
        for (int i = 0; i < probs.length; i++) { cum += probs[i]; if (r < cum) return values[i]; }
        return values[values.length - 1];
    }
}
