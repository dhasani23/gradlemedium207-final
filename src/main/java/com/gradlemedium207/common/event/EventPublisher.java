package com.gradlemedium207.common.event;

import java.util.List;

/**
 * Interface for publishing events across different modules in the application.
 * Provides methods to publish events to specific modules or broadcast to all modules.
 * 
 * @author gradlemedium207
 */
public interface EventPublisher {
    
    /**
     * Publishes an event to all modules in the system.
     *
     * @param event the event to publish
     * @param <T> the type of the event
     * @return true if the event was successfully published, false otherwise
     */
    <T> boolean publishEvent(T event);
    
    /**
     * Publishes an event to specific target modules.
     *
     * @param event the event to publish
     * @param targetModules list of module names to receive the event
     * @param <T> the type of the event
     * @return true if the event was successfully published to all target modules, false otherwise
     */
    <T> boolean publishEventToModules(T event, List<String> targetModules);
    
    /**
     * Registers an event handler for a specific event type.
     *
     * @param eventType the class of the event type to handle
     * @param handler the event handler to process events
     * @param <T> the type of the event
     */
    <T> void registerEventHandler(Class<T> eventType, EventHandler<T> handler);
    
    /**
     * Unregisters an event handler for a specific event type.
     *
     * @param eventType the class of the event type
     * @param handler the event handler to unregister
     * @param <T> the type of the event
     */
    <T> void unregisterEventHandler(Class<T> eventType, EventHandler<T> handler);
}