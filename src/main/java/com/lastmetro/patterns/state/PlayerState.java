package com.lastmetro.patterns.state;

import com.lastmetro.model.Commuter;

/**
 * State Pattern interface governing player movement and hitbox behavior.
 */
public interface PlayerState {
    /**
     * Handles a jump-button press in the current movement state.
     * @param player commuter receiving the input
     */
    void handleJumpPress(Commuter player);
    /**
     * Handles a jump-button release so a state can adjust or ignore the jump.
     * @param player commuter receiving the input
     */
    void handleJumpRelease(Commuter player);
    /**
     * Handles slide input, including a fast-fall while airborne.
     * @param player commuter receiving the input
     * @param sliding whether slide is held
     */
    void handleSlide(Commuter player, boolean sliding);
    /**
     * Advances movement physics for this state.
     * @param player commuter to update
     * @param deltaTime elapsed simulation time in seconds
     */
    void update(Commuter player, double deltaTime);
    /**
     * Returns the state label used by the interface and diagnostics.
     * @return the state name
     */
    String getStateName();
}