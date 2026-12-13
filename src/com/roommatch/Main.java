package com.roommatch;

import com.roommatch.Enums.*;
import java.util.*;

public class Main {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        runTests();
        System.out.printf("%nTests: %d passed, %d failed%n", passed, failed);
        if (failed > 0) System.exit(1);
        demo();
    }

    // ---------------- self-checks ----------------
    private static void runTests() {
        MatchEngine engine = new MatchEngine();
        Profile homeA = Profile.builder(20, "HomeA").workFromHome(true).build();
Profile homeB = Profile.builder(21, "HomeB").workFromHome(true).build();
Profile outA = Profile.builder(22, "OutA").workFromHome(false).build();
Profile outB = Profile.builder(23, "OutB").workFromHome(false).build();

check("both working from home scores lower than both out all day",
        engine.evaluate(homeA, homeB).score() < engine.evaluate(outA, outB).score());
check("both-at-home pair gets a risk flag",
        engine.evaluate(homeA, homeB).risks().stream().anyMatch(r -> r.contains("work from home")));
        Profile base = Profile.builder(1, "Base").areas("Kothrud").sleep(23, 7).build();
        Profile twin = Profile.builder(2, "Twin").areas("Kothrud").sleep(23, 7).build();
        check("identical lifestyles score ~100", engine.evaluate(base, twin).score() >= 99.0);

        Profile smoker = Profile.builder(3, "Smoker").smokes(true).build();
        Profile strictNonSmoker = Profile.builder(4, "Strict").smokingTolerance(Tolerance.NEVER).build();
        check("smoking dealbreaker filters pair", engine.rejectionReason(strictNonSmoker, smoker).isPresent());
        check("dealbreaker is mutual (either order)", engine.rejectionReason(smoker, strictNonSmoker).isPresent());

        Profile otherCity = Profile.builder(5, "Elsewhere").city("Bengaluru").build();
        check("different city filtered", engine.rejectionReason(base, otherCity).isPresent());

        Profile woman = Profile.builder(6, "Woman").gender(Gender.FEMALE).genderPref(GenderPref.SAME_ONLY).build();
        check("same-gender-only respected", engine.rejectionReason(base, woman).isPresent());

        Profile poorBudget = Profile.builder(7, "Cheap").budget(2000, 3000).build();
        check("non-overlapping budgets filtered", engine.rejectionReason(base, poorBudget).isPresent());

        Profile beforeMidnight = Profile.builder(8, "A").sleep(23.5, 7).build();
        Profile afterMidnight = Profile.builder(9, "B").sleep(0.5, 7).build();
        Profile earlyBird = Profile.builder(10, "Early").sleep(21.0, 5).build();
        check("midnight wrap-around handled (23:30 vs 00:30 is 1h)",
                engine.evaluate(beforeMidnight, afterMidnight).score() > engine.evaluate(beforeMidnight, earlyBird).score());

        Profile owl = Profile.builder(11, "Owl").sleep(3, 11).cleanliness(1).noise(5).guests(5).build();
        Profile monk = Profile.builder(12, "Monk").sleep(22, 5.5).cleanliness(5).noise(1).guests(1).build();
        MatchResult bad = engine.evaluate(owl, monk);
        check("opposite lifestyles score low", bad.score() < 40.0);
        check("opposite lifestyles produce risk flags", bad.risks().size() >= 3);

        List<Profile> pool = SyntheticData.generate(300, 42);
        List<MatchResult> top = engine.findMatches(pool.get(0), pool, 10, 0);
        boolean sorted = true;
        for (int i = 1; i < top.size(); i++) if (top.get(i - 1).score() < top.get(i).score()) sorted = false;
        check("results sorted best-first", sorted);
        check("seeker never matched with self", top.stream().noneMatch(r -> r.candidate().id == pool.get(0).id));
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + name);
        if (ok) passed++; else failed++;
    }

    // ---------------- demo ----------------
    private static void demo() {
        MatchEngine engine = new MatchEngine();
        List<Profile> pool = SyntheticData.generate(300, 42);

        Profile me = Profile.builder(0, "Demo User")
                .age(24).gender(Gender.MALE).city("Pune").areas("Kothrud", "Baner")
                .budget(6000, 12000).sleep(23.0, 7.0)
                .smokes(false).drinks(false).diet(Diet.VEG)
                .cleanliness(4).noise(2).guests(2)
                .genderPref(GenderPref.SAME_ONLY)
                .smokingTolerance(Tolerance.NEVER).drinkingTolerance(Tolerance.PREFER_NOT)
                .dietMatch(Importance.PREFERRED)
                .weights(new Weights().set(Weights.SLEEP, 10).set(Weights.CLEANLINESS, 9))
                .build();

        long removed = pool.stream().filter(p -> engine.rejectionReason(me, p).isPresent()).count();
        System.out.printf("%nDemo: %s | pool = %d users | removed by hard filters = %d | scored = %d%n",
                me.name, pool.size(), removed, pool.size() - removed);

        int rank = 1;
        for (MatchResult r : engine.findMatches(me, pool, 5, 0)) {
            Profile c = r.candidate();
            System.out.printf("%n#%d  %s (#%d)  %.1f%%  [%s]%n", rank++, c.name, c.id, r.score(), r.label());
            r.reasons().forEach(s -> System.out.println("     + " + s));
            r.risks().forEach(s -> System.out.println("     ! " + s));
        }
    }
}
