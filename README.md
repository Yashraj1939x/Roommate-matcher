# Roommate Matching Engine (Java)

Layer 1: hard filters (city, budget overlap, gender, smoking/drinking/diet dealbreakers; checked both ways)
Layer 2: weighted compatibility score (each user's own weights, combined with a geometric mean)

## Run (needs JDK 17+)
    mkdir out
    javac -d out src/com/roommatch/*.java
    java -cp out com.roommatch.Main

Main runs 11 self-checks, then a demo against 300 synthetic users.

## Files
- Enums.java, Weights.java, Profile.java: data model
- MatchEngine.java: filters + scoring + rule-based explanations
- MatchResult.java: score, factor breakdown, reasons, risks
- SyntheticData.java: fake users (names are random, not tied to gender)
- Main.java: tests + demo
