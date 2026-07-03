package com.example.book.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class BorrowDTO {
    private Long memberId;
    private Long bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private String note;
}
