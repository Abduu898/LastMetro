package com.lastmetro.strategy;

import com.lastmetro.model.Hazard;

/** Movement behavior applied by a hazard for each simulation step. */
public interface MovementStrategy {
    void move(Hazard hazard, double baseScrollSpeed, double deltaTime);
}