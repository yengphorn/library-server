package com.example.book.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    
    // Queue names
    public static final String BOOK_CREATED_QUEUE = "book.created.queue";
    public static final String BOOK_UPDATED_QUEUE = "book.updated.queue";
    public static final String BOOK_DELETED_QUEUE = "book.deleted.queue";
    public static final String BOOK_BORROWED_QUEUE = "book.borrowed.queue";
    public static final String BOOK_RETURNED_QUEUE = "book.returned.queue";
    
    // Exchange names
    public static final String BOOK_EXCHANGE = "book.exchange";
    
    // Routing keys
    public static final String BOOK_CREATED_ROUTING_KEY = "book.created";
    public static final String BOOK_UPDATED_ROUTING_KEY = "book.updated";
    public static final String BOOK_DELETED_ROUTING_KEY = "book.deleted";
    public static final String BOOK_BORROWED_ROUTING_KEY = "book.borrowed";
    public static final String BOOK_RETURNED_ROUTING_KEY = "book.returned";
    
    // Declare Exchange
    @Bean
    public TopicExchange bookExchange() {
        return new TopicExchange(BOOK_EXCHANGE, true, false);
    }
    
    // Declare Queues
    @Bean
    public Queue bookCreatedQueue() {
        return new Queue(BOOK_CREATED_QUEUE, true);
    }
    
    @Bean
    public Queue bookUpdatedQueue() {
        return new Queue(BOOK_UPDATED_QUEUE, true);
    }
    
    @Bean
    public Queue bookDeletedQueue() {
        return new Queue(BOOK_DELETED_QUEUE, true);
    }
    
    @Bean
    public Queue bookBorrowedQueue() {
        return new Queue(BOOK_BORROWED_QUEUE, true);
    }
    
    @Bean
    public Queue bookReturnedQueue() {
        return new Queue(BOOK_RETURNED_QUEUE, true);
    }
    
    // Bind Queues to Exchange
    @Bean
    public Binding bookCreatedBinding() {
        return BindingBuilder.bind(bookCreatedQueue())
                .to(bookExchange())
                .with(BOOK_CREATED_ROUTING_KEY);
    }
    
    @Bean
    public Binding bookUpdatedBinding() {
        return BindingBuilder.bind(bookUpdatedQueue())
                .to(bookExchange())
                .with(BOOK_UPDATED_ROUTING_KEY);
    }
    
    @Bean
    public Binding bookDeletedBinding() {
        return BindingBuilder.bind(bookDeletedQueue())
                .to(bookExchange())
                .with(BOOK_DELETED_ROUTING_KEY);
    }
    
    @Bean
    public Binding bookBorrowedBinding() {
        return BindingBuilder.bind(bookBorrowedQueue())
                .to(bookExchange())
                .with(BOOK_BORROWED_ROUTING_KEY);
    }
    
    @Bean
    public Binding bookReturnedBinding() {
        return BindingBuilder.bind(bookReturnedQueue())
                .to(bookExchange())
                .with(BOOK_RETURNED_ROUTING_KEY);
    }
}
