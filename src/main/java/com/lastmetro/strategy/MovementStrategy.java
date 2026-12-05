package com.lastmetro.strategy;

import com.lastmetro.model.Hazard;

/** Movement behavior applied by a hazard for each simulation step. */
public interface MovementStrategy {
    /**
     * Moves a hazard for one simulation step.
     * @param hazard hazard to move
     * @param baseScrollSpeed route scroll speed in pixels per second
     * @param deltaTime elapsed simulation time in seconds
     */
    void move(Hazard hazard, double baseScrollSpeed, double deltaTime);
}