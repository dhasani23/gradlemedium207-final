package com.gradlemedium207.common.event;

/**
 * Generic interface for handling events of a specific type.
 * Event handlers are registered with the EventPublisher to receive specific events.
 * 
 * @param <T> the type of event this handler processes
 * @author gradlemedium207
 */
public interface EventHandler<T> {
    
    /**
     * Handles an event of the specified type.
     *
     * @param event the event to handle
     */
    void handleEvent(T event);
    
    /**
     * Determines if this handler can process the given event.
     *
     * @param event the event to check
     * @return true if this handler can process the event, false otherwise
     */
    boolean canHandle(T event);
}