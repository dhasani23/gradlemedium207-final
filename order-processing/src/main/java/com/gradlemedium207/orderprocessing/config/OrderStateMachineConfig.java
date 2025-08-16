package com.gradlemedium207.orderprocessing.config;

import com.gradlemedium207.orderprocessing.enums.OrderStatus;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.EnableStateMachine;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.config.StateMachineBuilder;

import java.util.EnumSet;

/**
 * Configuration class for order state machine setup.
 * Extends StateMachineConfigurerAdapter to configure states and transitions
 * for the order lifecycle using Spring State Machine.
 * 
 * @author gradlemedium207
 */
@Configuration
@EnableStateMachine
public class OrderStateMachineConfig extends StateMachineConfigurerAdapter<OrderStatus, String> {

    /**
     * Configures the states for order state machine.
     * Defines the initial state and possible states based on the OrderStatus enum.
     * 
     * @param states the state configurer
     * @throws Exception if there's an error configuring the states
     */
    @Override
    public void configure(StateMachineStateConfigurer<OrderStatus, String> states) throws Exception {
        states
            .withStates()
            .initial(OrderStatus.PENDING)
            .states(EnumSet.allOf(OrderStatus.class))
            .end(OrderStatus.DELIVERED)
            .end(OrderStatus.CANCELLED)
            .end(OrderStatus.RETURNED);
    }

    /**
     * Configures the transitions for order state machine.
     * Defines all possible transitions between order states and the events that trigger them.
     * 
     * @param transitions the transition configurer
     * @throws Exception if there's an error configuring the transitions
     */
    @Override
    public void configure(StateMachineTransitionConfigurer<OrderStatus, String> transitions) throws Exception {
        transitions
            // From PENDING state
            .withExternal()
                .source(OrderStatus.PENDING)
                .target(OrderStatus.CONFIRMED)
                .event("CONFIRM")
                .and()
            .withExternal()
                .source(OrderStatus.PENDING)
                .target(OrderStatus.CANCELLED)
                .event("CANCEL")
                .and()
                
            // From CONFIRMED state
            .withExternal()
                .source(OrderStatus.CONFIRMED)
                .target(OrderStatus.PROCESSING)
                .event("PROCESS")
                .and()
            .withExternal()
                .source(OrderStatus.CONFIRMED)
                .target(OrderStatus.CANCELLED)
                .event("CANCEL")
                .and()
                
            // From PROCESSING state
            .withExternal()
                .source(OrderStatus.PROCESSING)
                .target(OrderStatus.SHIPPED)
                .event("SHIP")
                .and()
            .withExternal()
                .source(OrderStatus.PROCESSING)
                .target(OrderStatus.CANCELLED)
                .event("CANCEL")
                .and()
                
            // From SHIPPED state
            .withExternal()
                .source(OrderStatus.SHIPPED)
                .target(OrderStatus.DELIVERED)
                .event("DELIVER")
                .and()
                
            // From DELIVERED state
            .withExternal()
                .source(OrderStatus.DELIVERED)
                .target(OrderStatus.RETURNED)
                .event("RETURN");
    }
    
    /**
     * Additional configuration for state machine including listeners.
     * 
     * @param config the state machine configuration configurer
     * @throws Exception if there's an error with the configuration
     */
    @Override
    public void configure(StateMachineConfigurationConfigurer<OrderStatus, String> config) throws Exception {
        config
            .withConfiguration()
            .autoStartup(true)
            .listener(orderStateChangeListener());
    }
    
    /**
     * Creates a listener for state machine state changes.
     * 
     * @return a state machine listener
     */
    @Bean
    public StateMachineListener<OrderStatus, String> orderStateChangeListener() {
        return new StateMachineListenerAdapter<OrderStatus, String>() {
            @Override
            public void stateChanged(State<OrderStatus, String> from, State<OrderStatus, String> to) {
                if (from != null && to != null) {
                    System.out.println("Order state changed from " + from.getId() + " to " + to.getId());
                    // TODO: Implement proper logging or event publishing
                }
            }
        };
    }
    
    /**
     * Creates and returns the state machine bean.
     * This bean is used by the OrderStateMachineService to manage order state transitions.
     * 
     * @return a configured StateMachine instance
     * @throws Exception if there's an error creating the state machine
     */
    @Bean
    public StateMachine<OrderStatus, String> stateMachine() throws Exception {
        // FIXME: Consider using StateMachineFactory for creating per-order state machines
        return this.buildStateMachine();
    }
    
    /**
     * Builds and returns a state machine based on the configuration.
     * This method is called by the stateMachine() bean method.
     * 
     * @return a configured StateMachine instance
     * @throws Exception if there's an error creating the state machine
     */
    private StateMachine<OrderStatus, String> buildStateMachine() throws Exception {
        // Use spring-statemachine's builder pattern to create the state machine
        StateMachineBuilder.Builder<OrderStatus, String> builder = StateMachineBuilder.builder();
        
        // Configure states
        builder.configureStates()
            .withStates()
            .initial(OrderStatus.PENDING)
            .states(EnumSet.allOf(OrderStatus.class))
            .end(OrderStatus.DELIVERED)
            .end(OrderStatus.CANCELLED)
            .end(OrderStatus.RETURNED);
        
        // Configure transitions
        builder.configureTransitions()
            // From PENDING state
            .withExternal()
                .source(OrderStatus.PENDING)
                .target(OrderStatus.CONFIRMED)
                .event("CONFIRM")
                .and()
            .withExternal()
                .source(OrderStatus.PENDING)
                .target(OrderStatus.CANCELLED)
                .event("CANCEL")
                .and()
                
            // From CONFIRMED state
            .withExternal()
                .source(OrderStatus.CONFIRMED)
                .target(OrderStatus.PROCESSING)
                .event("PROCESS")
                .and()
            .withExternal()
                .source(OrderStatus.CONFIRMED)
                .target(OrderStatus.CANCELLED)
                .event("CANCEL")
                .and()
                
            // From PROCESSING state
            .withExternal()
                .source(OrderStatus.PROCESSING)
                .target(OrderStatus.SHIPPED)
                .event("SHIP")
                .and()
            .withExternal()
                .source(OrderStatus.PROCESSING)
                .target(OrderStatus.CANCELLED)
                .event("CANCEL")
                .and()
                
            // From SHIPPED state
            .withExternal()
                .source(OrderStatus.SHIPPED)
                .target(OrderStatus.DELIVERED)
                .event("DELIVER")
                .and()
                
            // From DELIVERED state
            .withExternal()
                .source(OrderStatus.DELIVERED)
                .target(OrderStatus.RETURNED)
                .event("RETURN");
        
        // Configure other features
        builder.configureConfiguration()
            .withConfiguration()
            .autoStartup(true)
            .listener(orderStateChangeListener());
        
        return builder.build();
    }
}