package com.example.book.messaging;

import com.example.book.dto.BookEventMessage;
import com.example.book.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookProducer {
    
    private final RabbitTemplate rabbitTemplate;
    
    public void sendBookCreatedEvent(BookEventMessage message) {
        log.info("Publishing book created event: {}", message.getBookId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.BOOK_EXCHANGE,
                RabbitMQConfig.BOOK_CREATED_ROUTING_KEY,
                message
        );
    }
    
    public void sendBookUpdatedEvent(BookEventMessage message) {
        log.info("Publishing book updated event: {}", message.getBookId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.BOOK_EXCHANGE,
                RabbitMQConfig.BOOK_UPDATED_ROUTING_KEY,
                message
        );
    }
    
    public void sendBookDeletedEvent(BookEventMessage message) {
        log.info("Publishing book deleted event: {}", message.getBookId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.BOOK_EXCHANGE,
                RabbitMQConfig.BOOK_DELETED_ROUTING_KEY,
                message
        );
    }
    
    public void sendBookBorrowedEvent(BookEventMessage message) {
        log.info("Publishing book borrowed event: {}", message.getBookId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.BOOK_EXCHANGE,
                RabbitMQConfig.BOOK_BORROWED_ROUTING_KEY,
                message
        );
    }
    
    public void sendBookReturnedEvent(BookEventMessage message) {
        log.info("Publishing book returned event: {}", message.getBookId());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.BOOK_EXCHANGE,
                RabbitMQConfig.BOOK_RETURNED_ROUTING_KEY,
                message
        );
    }
}
