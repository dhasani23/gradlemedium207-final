package com.gradlemedium207.orderprocessing.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for RabbitMQ message queues and exchanges.
 * This class sets up the necessary queues, exchanges and bindings for handling
 * order processing related message events like order creation, cancellation,
 * and inventory management.
 */
@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.orders}")
    private String orderExchangeName;

    @Value("${rabbitmq.queue.order-created}")
    private String orderCreatedQueueName;

    @Value("${rabbitmq.queue.order-cancelled}")
    private String orderCancelledQueueName;

    @Value("${rabbitmq.queue.inventory}")
    private String inventoryQueueName;

    @Value("${rabbitmq.routing-key.order-created}")
    private String orderCreatedRoutingKey;

    @Value("${rabbitmq.routing-key.order-cancelled}")
    private String orderCancelledRoutingKey;

    /**
     * Creates a topic exchange for order events.
     * This exchange will route messages to appropriate queues based on routing keys.
     * 
     * @return the configured TopicExchange instance
     */
    @Bean
    public TopicExchange orderExchange() {
        // Create a durable exchange that won't be deleted when RabbitMQ restarts
        return new TopicExchange(orderExchangeName, true, false);
    }

    /**
     * Creates a queue for order created events.
     * This queue will receive notifications when new orders are created.
     * 
     * @return the configured Queue instance for order created events
     */
    @Bean
    public Queue orderCreatedQueue() {
        // Create a durable queue that won't be deleted when RabbitMQ restarts
        return new Queue(orderCreatedQueueName, true);
    }

    /**
     * Creates a queue for order cancelled events.
     * This queue will receive notifications when orders are cancelled.
     * 
     * @return the configured Queue instance for order cancelled events
     */
    @Bean
    public Queue orderCancelledQueue() {
        // Create a durable queue that won't be deleted when RabbitMQ restarts
        return new Queue(orderCancelledQueueName, true);
    }

    /**
     * Creates a queue for inventory events.
     * This queue will receive notifications related to inventory changes.
     * 
     * @return the configured Queue instance for inventory events
     */
    @Bean
    public Queue inventoryQueue() {
        // Create a durable queue that won't be deleted when RabbitMQ restarts
        return new Queue(inventoryQueueName, true);
    }

    /**
     * Binds the order created queue to the order exchange with the appropriate routing key.
     * 
     * @return the configured Binding between the exchange and the order created queue
     */
    @Bean
    public Binding bindOrderCreatedQueue() {
        return BindingBuilder
                .bind(orderCreatedQueue())
                .to(orderExchange())
                .with(orderCreatedRoutingKey);
    }

    /**
     * Binds the order cancelled queue to the order exchange with the appropriate routing key.
     * 
     * @return the configured Binding between the exchange and the order cancelled queue
     */
    @Bean
    public Binding bindOrderCancelledQueue() {
        return BindingBuilder
                .bind(orderCancelledQueue())
                .to(orderExchange())
                .with(orderCancelledRoutingKey);
    }

    /**
     * Creates a message converter that handles conversion between Java objects and 
     * JSON messages in RabbitMQ.
     * 
     * @return the configured MessageConverter instance
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Creates a RabbitTemplate for publishing messages to RabbitMQ.
     * The template is configured with a JSON message converter for serializing
     * Java objects to JSON format.
     * 
     * @param connectionFactory the RabbitMQ connection factory
     * @return the configured RabbitTemplate instance
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        
        // FIXME: Handle failed message publishing with retry mechanism
        
        return template;
    }

    /**
     * Configures a RabbitMQ listener container factory for consuming messages.
     * 
     * @param connectionFactory the RabbitMQ connection factory
     * @return the configured SimpleRabbitListenerContainerFactory instance
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setConcurrentConsumers(3);
        factory.setMaxConcurrentConsumers(10);
        
        // TODO: Configure error handling for message processing failures
        
        return factory;
    }
}