package com.example.book.service;

import com.example.book.dto.BorrowDTO;
import com.example.book.entity.Borrow;
import com.example.book.repository.BorrowRepository;
import org.springframework.stereotype.Service;

@Service
public class BorrowService {

    private final BorrowRepository borrowRepository;

    public BorrowService(BorrowRepository borrowRepository) {
        this.borrowRepository = borrowRepository;
    }

    public BorrowDTO createBorrow(BorrowDTO dto) {
        // Map DTO → Entity
        Borrow borrow = new Borrow();
        borrow.setMemberId(dto.getMemberId());
        borrow.setBookId(dto.getBookId());
        borrow.setBorrowDate(dto.getBorrowDate());
        borrow.setDueDate(dto.getDueDate());
        borrow.setNote(dto.getNote());
        borrow.setReturned(false);

        // Save to DB
        Borrow saved = borrowRepository.save(borrow);

        // Map Entity → DTO
        BorrowDTO result = new BorrowDTO();
        result.setMemberId(saved.getMemberId());
        result.setBookId(saved.getBookId());
        result.setBorrowDate(saved.getBorrowDate());
        result.setDueDate(saved.getDueDate());
        result.setNote(saved.getNote());

        return result;
    }
}
