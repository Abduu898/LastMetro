package com.lastmetro.model;

import com.lastmetro.patterns.factory.HazardFactory;
import com.lastmetro.patterns.factory.HazardFactory.Pattern;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Builds the hazards and pickups for the next route pattern. */
final class RoutePatternSpawner {
    private final HazardFactory hazardFactory;
    private boolean openingPattern = true;
    private Pattern previousPattern;
    private double nextPatternDistance = 1;
    private double nextHeartDistance = 65;

    RoutePatternSpawner(HazardFactory hazardFactory) {
        this.hazardFactory = Objects.requireNonNull(hazardFactory, "hazardFactory");
    }

    PatternBatch spawn(Request request) {
        if (request.distanceMeters() < nextPatternDistance) return null;

        double x = request.screenWidth() + 170;
        double spacing = request.spacing();
        double approachReserve = request.routeStage() == 2 ? 12 : 6;
        if (request.distanceMeters() + (x + 870 * spacing - request.playerX()) / 40
                > request.sectionEnd() - approachReserve) return null;

        Pattern pattern = hazardFactory.choosePattern(request.routeStage(), openingPattern, previousPattern);
        if (!openingPattern && pattern != Pattern.EMPTY && request.distanceMeters() >= nextHeartDistance)
            pattern = Pattern.RECOVERY;
        openingPattern = false;
        previousPattern = pattern;

        List<Hazard> hazards = new ArrayList<>();
        List<Coin> coins = new ArrayList<>();
        List<Ticket> tickets = new ArrayList<>();
        List<HeartPickup> heartPickups = new ArrayList<>();
        double length = createPattern(pattern, request, x, spacing, hazards, coins, tickets, heartPickups);
        double recovery = request.routeStage() == 0 ? 600 : request.routeStage() == 1 ? 530 : 460;
        nextPatternDistance = request.distanceMeters() + (length + recovery) * spacing / 40;
        return new PatternBatch(hazards, coins, tickets, heartPickups);
    }

    private double createPattern(Pattern pattern, Request request, double x, double spacing,
                                 List<Hazard> hazards, List<Coin> coins, List<Ticket> tickets,
                                 List<HeartPickup> heartPickups) {
        return switch (pattern) {
            case TOKENS, RECOVERY -> {
                addTrail(coins, x + 350 * spacing, 67, 4, 54, spacing, request.groundY());
                for (int i = 0; i < 7; i++) {
                    double lift = Math.sin((i + 1) * Math.PI / 8) * 100;
                    coins.add(new Coin(x + (350 + i * 31) * spacing, request.groundY() - 64 - lift));
                }
                if (request.distanceMeters() >= nextHeartDistance) {
                    heartPickups.add(new HeartPickup(x + 443 * spacing, request.groundY() - 148));
                    nextHeartDistance = request.distanceMeters() + 100;
                }
                if (pattern == Pattern.RECOVERY)
                    tickets.add(new Ticket(x + 520 * spacing, request.groundY() - 124));
                yield 650;
            }
            case BARRIER, CRATE, SCOOTER, SKID -> {
                addJumpChallenge(hazards, coins, x, spacing, pattern, request);
                yield 300;
            }
            case TRANSFER, PLATFORM -> {
                addJumpChallenge(hazards, coins, x, spacing,
                        pattern == Pattern.TRANSFER ? Pattern.BARRIER : Pattern.CRATE, request);
                // Preserve the landing and reaction window before the required slide.
                addSlideChallenge(hazards, coins,
                        x + (pattern == Pattern.TRANSFER ? 700 : 690) * spacing,
                        spacing, pattern == Pattern.PLATFORM, request.groundY());
                yield pattern == Pattern.TRANSFER ? 820 : 810;
            }
            case PIGEON -> {
                addSlideChallenge(hazards, coins, x, spacing, true, request.groundY());
                yield 260;
            }
            case EMPTY -> 0;
        };
    }

    private void addJumpChallenge(List<Hazard> hazards, List<Coin> coins, double x, double spacing,
                                  Pattern pattern, Request request) {
        double target = x + 155 * spacing;
        hazards.add(switch (pattern) {
            case CRATE -> new StreetObstacle(target, request.groundY(), true);
            case SCOOTER -> new EScooter(target + (target - request.playerX()) * .05, request.groundY());
            case SKID -> new DogPoop(target, request.groundY());
            default -> new StreetObstacle(target, request.groundY(), false);
        });
        int[] heights = {78, 112, 144, 153, 139, 109, 76};
        for (int i = 0; i < heights.length; i++)
            coins.add(new Coin(x + i * 42 * spacing, request.groundY() - heights[i]));
        for (int offset : new int[] {258, 286, 315})
            coins.add(new Coin(x + offset * spacing, request.groundY() - 51, true));
    }

    private void addSlideChallenge(List<Hazard> hazards, List<Coin> coins, double target,
                                   double spacing, boolean pigeon, double groundY) {
        hazards.add(pigeon ? new Pigeon(target, groundY) : new OverheadSign(target, groundY));
        addTrail(coins, target - 66 * spacing, 33, 6, 32, spacing, groundY);
    }

    private void addTrail(List<Coin> coins, double x, int gap, int count, int height,
                          double spacing, double groundY) {
        for (int i = 0; i < count; i++) coins.add(new Coin(x + i * gap * spacing, groundY - height));
    }

    void beginSection(double distanceMeters) {
        openingPattern = true;
        previousPattern = null;
        nextPatternDistance = distanceMeters + 1;
    }

    void requestRecoveryAt(double distanceMeters) {
        nextHeartDistance = Math.min(nextHeartDistance, distanceMeters);
    }

    void reset() {
        beginSection(0);
        nextHeartDistance = 65;
    }

    record Request(int routeStage, double distanceMeters, double screenWidth, double groundY,
                   double playerX, double spacing, double sectionEnd) {}

    record PatternBatch(List<Hazard> hazards, List<Coin> coins, List<Ticket> tickets,
                        List<HeartPickup> heartPickups) {}
}
