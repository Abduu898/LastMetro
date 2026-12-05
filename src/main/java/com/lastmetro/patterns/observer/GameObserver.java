package com.lastmetro.patterns.observer;

/**
 * Observer Pattern interface decoupling game events from the JavaFX UI.
 */
/** Receives gameplay messages from the simulation without coupling it to JavaFX rendering. */
public interface GameObserver {
    void onSarcasticEvent(String message);
    void onFinaleTriggered(String reason);
}