package com.lastmetro.model;

import com.lastmetro.strategy.AerialSwoopStrategy;

/** Airborne hazard whose vertical position follows a swooping movement strategy. */
public class Pigeon extends Hazard {
    public Pigeon(double spawnX, double groundY) {
        super(spawnX, groundY - 95, 45, 35, new AerialSwoopStrategy(groundY - 95));
    }

    @Override
    public String onCollide(Commuter player) {
        player.applySlowDebuff(2.0);
        return "Pigeon collision! Slide under the next one.";
    }

    @Override
    public String getType() { return "PIGEON"; }
}
