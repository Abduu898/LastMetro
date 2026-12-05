package com.lastmetro.strategy;

import com.lastmetro.model.Hazard;

/** Moves ground hazards left at the route's current scroll speed. */
public class StaticGroundStrategy implements MovementStrategy {
    @Override
    public void move(Hazard hazard, double baseScrollSpeed, double deltaTime) {
        hazard.setX(hazard.getX() - baseScrollSpeed * deltaTime);
    }
}