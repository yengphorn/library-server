package com.example.book.service;

import com.example.book.dto.BookDTO;
import com.example.book.dto.BookEventMessage;
import com.example.book.entity.Book;
import com.example.book.messaging.BookProducer;
import com.example.book.repository.BookRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {
    
    private final BookRepository bookRepository;
    private final BookProducer bookProducer;
    
    @Transactional
    public BookDTO createBook(BookDTO bookDTO) {
        log.info("Creating new book: {}", bookDTO.getTitle());
        
        Book book = new Book();
        BeanUtils.copyProperties(bookDTO, book, "id", "createdAt", "updatedAt");
        book.setAvailableCopies(book.getTotalCopies());
        
        Book savedBook = bookRepository.save(book);
        
        // Publish event
        BookEventMessage event = new BookEventMessage();
        event.setEventId(UUID.randomUUID().toString());
        event.setEventType("CREATE");
        event.setBookId(savedBook.getId());
        BookDTO dto = new BookDTO();
        BeanUtils.copyProperties(savedBook, dto);
        event.setBookDTO(dto);
        event.setTimestamp(LocalDateTime.now());
        event.setSourceService("library-server");
        event.setMessage("New book created: " + savedBook.getTitle());
        
        bookProducer.sendBookCreatedEvent(event);
        
        return convertToDTO(savedBook);
    }
    
    @Transactional
    public BookDTO updateBook(Long bookId, BookDTO bookDTO) {
        log.info("Updating book: {}", bookId);
        
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        
        BeanUtils.copyProperties(bookDTO, book, "id", "createdAt");
        Book updatedBook = bookRepository.save(book);
        
        // Publish event
        BookEventMessage event = new BookEventMessage();
        event.setEventId(UUID.randomUUID().toString());
        event.setEventType("UPDATE");
        event.setBookId(updatedBook.getId());
        event.setBookDTO(convertToDTO(updatedBook));
        event.setTimestamp(LocalDateTime.now());
        event.setSourceService("library-server");
        event.setMessage("Book updated: " + updatedBook.getTitle());
        
        bookProducer.sendBookUpdatedEvent(event);
        
        return convertToDTO(updatedBook);
    }
    
    @Transactional
    public void deleteBook(Long bookId) {
        log.info("Deleting book: {}", bookId);
        
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        
        bookRepository.delete(book);
        
        // Publish event
        BookEventMessage event = new BookEventMessage();
        event.setEventId(UUID.randomUUID().toString());
        event.setEventType("DELETE");
        event.setBookId(bookId);
        event.setTimestamp(LocalDateTime.now());
        event.setSourceService("library-server");
        event.setMessage("Book deleted: " + book.getTitle());
        
        bookProducer.sendBookDeletedEvent(event);
    }
    
    public BookDTO getBookById(Long bookId) {
        log.info("Fetching book with id: {}", bookId);
        return bookRepository.findById(bookId)
                .map(this::convertToDTO)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
    }
    
    public BookDTO getBookByIsbn(String isbn) {
        log.info("Fetching book with isbn: {}", isbn);
        return bookRepository.findByIsbn(isbn)
                .map(this::convertToDTO)
                .orElseThrow(() -> new RuntimeException("Book not found with isbn: " + isbn));
    }
    
    public List<BookDTO> getAllBooks() {
        log.info("Fetching all books");
        return bookRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<BookDTO> getBooksByAuthor(String author) {
        log.info("Fetching books by author: {}", author);
        return bookRepository.findByAuthor(author).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<BookDTO> getBooksByCategory(String category) {
        log.info("Fetching books by category: {}", category);
        return bookRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<BookDTO> searchBooks(String title) {
        log.info("Searching books with title: {}", title);
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<BookDTO> getAvailableBooks() {
        log.info("Fetching available books");
        return bookRepository.findAvailableBooks().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public BookDTO borrowBook(Long bookId) {
        log.info("Borrowing book: {}", bookId);
        
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        
        if (book.getAvailableCopies() <= 0) {
            throw new RuntimeException("No available copies for book: " + book.getTitle());
        }
        
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        Book updatedBook = bookRepository.save(book);
        
        // Publish event
        BookEventMessage event = new BookEventMessage();
        event.setEventId(UUID.randomUUID().toString());
        event.setEventType("BORROW");
        event.setBookId(updatedBook.getId());
        event.setBookDTO(convertToDTO(updatedBook));
        event.setTimestamp(LocalDateTime.now());
        event.setSourceService("library-server");
        event.setMessage("Book borrowed: " + updatedBook.getTitle());
        
        bookProducer.sendBookBorrowedEvent(event);
        
        return convertToDTO(updatedBook);
    }
    
    @Transactional
    public BookDTO returnBook(Long bookId) {
        log.info("Returning book: {}", bookId);
        
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new RuntimeException("Cannot return more copies than total for book: " + book.getTitle());
        }
        
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        Book updatedBook = bookRepository.save(book);
        
        // Publish event
        BookEventMessage event = new BookEventMessage();
        event.setEventId(UUID.randomUUID().toString());
        event.setEventType("RETURN");
        event.setBookId(updatedBook.getId());
        event.setBookDTO(convertToDTO(updatedBook));
        event.setTimestamp(LocalDateTime.now());
        event.setSourceService("library-server");
        event.setMessage("Book returned: " + updatedBook.getTitle());
        
        bookProducer.sendBookReturnedEvent(event);
        
        return convertToDTO(updatedBook);
    }
    
    private BookDTO convertToDTO(Book book) {
        BookDTO dto = new BookDTO();
        BeanUtils.copyProperties(book, dto);
        return dto;
    }
}
