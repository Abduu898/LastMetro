package com.lastmetro.patterns.observer;

/**
 * Observer Pattern interface decoupling game events from the JavaFX UI.
 */
/** Receives gameplay messages from the simulation without coupling it to JavaFX rendering. */
public interface GameObserver {
    /**
     * Displays a gameplay message such as damage, recovery, or a clean section.
     * @param message message produced by the simulation
     */
    void onSarcasticEvent(String message);
    /**
     * Reports a run ending so the application can show its result screen.
     * @param reason explanation of the ending
     */
    void onFinaleTriggered(String reason);
}