package com.example.book.messaging;

import com.example.book.dto.BookEventMessage;
import com.example.book.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BookConsumer {
    
    @RabbitListener(queues = RabbitMQConfig.BOOK_CREATED_QUEUE)
    public void handleBookCreatedEvent(BookEventMessage message) {
        log.info("Received book created event: {} - Title: {}", 
                message.getBookId(), message.getBookDTO().getTitle());
        // Process the created book event
        // You can add business logic here like sending notifications, updating cache, etc.
    }
    
    @RabbitListener(queues = RabbitMQConfig.BOOK_UPDATED_QUEUE)
    public void handleBookUpdatedEvent(BookEventMessage message) {
        log.info("Received book updated event: {} - Title: {}", 
                message.getBookId(), message.getBookDTO().getTitle());
        // Process the updated book event
    }
    
    @RabbitListener(queues = RabbitMQConfig.BOOK_DELETED_QUEUE)
    public void handleBookDeletedEvent(BookEventMessage message) {
        log.info("Received book deleted event: {}", message.getBookId());
        // Process the deleted book event
    }
    
    @RabbitListener(queues = RabbitMQConfig.BOOK_BORROWED_QUEUE)
    public void handleBookBorrowedEvent(BookEventMessage message) {
        log.info("Received book borrowed event: {} - Available copies: {}", 
                message.getBookId(), message.getBookDTO().getAvailableCopies());
        // Process the borrowed book event
    }
    
    @RabbitListener(queues = RabbitMQConfig.BOOK_RETURNED_QUEUE)
    public void handleBookReturnedEvent(BookEventMessage message) {
        log.info("Received book returned event: {} - Available copies: {}", 
                message.getBookId(), message.getBookDTO().getAvailableCopies());
        // Process the returned book event
    }
}
