package com.example.book.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookEventMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @JsonProperty("event_id")
    private String eventId;
    
    @JsonProperty("event_type")
    private String eventType; // CREATE, UPDATE, DELETE, BORROW, RETURN
    
    @JsonProperty("book_id")
    private Long bookId;
    
    @JsonProperty("book_dto")
    private BookDTO bookDTO;
    
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    @JsonProperty("source_service")
    private String sourceService;
    
    @JsonProperty("message")
    private String message;
}
