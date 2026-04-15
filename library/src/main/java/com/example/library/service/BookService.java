package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.BookTransaction;
import com.example.library.model.Member;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BookTransactionRepository;
import com.example.library.exception.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookService {

    @Autowired
    private BookRepository repo;

    @Autowired
    private MemberService memberService;

    @Autowired
    private BookTransactionRepository transactionRepo;

    public Book addBook(Book book) {
        return repo.save(book);
    }

    public List<Book> getAllBooks() {
        return repo.findAll();
    }

    public Book getBookById(int id) {
        return repo.findById(id).orElseThrow(() -> new BookNotFoundException("Book not found with ID: " + id));
    }

    public Book issueBook(int bookId, int memberId) {
        Book book = getBookById(bookId);
        if (!"Available".equals(book.getStatus())) {
            throw new BookNotAvailableException("Book is not available for issue.");
        }
        
        Member member = memberService.getMemberById(memberId);
        if (member.getIssuedBooks() != null && member.getIssuedBooks().size() >= 3) {
            throw new MemberBookLimitException("Member has reached the limit of 3 issued books");
        }
        
        book.setStatus("Issued");
        book.setIssuedTo(member);
        book.setIssuedDate(LocalDate.now());
        book.setDueDate(LocalDate.now().plusDays(14));
        book.setFineAmount(0);

        Book savedBook = repo.save(book);

        // Create transaction log entry
        BookTransaction tx = new BookTransaction();
        tx.setBook(savedBook);
        tx.setMember(member);
        tx.setIssuedDate(savedBook.getIssuedDate());
        tx.setDueDate(savedBook.getDueDate());
        tx.setStatus("Active");
        transactionRepo.save(tx);

        return savedBook;
    }

    public Book returnBook(int id) {
        Book book = getBookById(id);

        double fine;
        if (book.getDueDate() != null && LocalDate.now().isAfter(book.getDueDate())) {
            long daysOverdue = ChronoUnit.DAYS.between(book.getDueDate(), LocalDate.now());
            fine = daysOverdue * 5.0;
            book.setFineAmount(fine);
        } else {
            fine = 0;
            book.setFineAmount(0);
        }

        // Close the open transaction log entry (fine must be effectively final for lambda)
        final double finalFine = fine;
        transactionRepo.findByBook_BookIdAndStatus(id, "Active").ifPresent(tx -> {
            tx.setReturnedDate(LocalDate.now());
            tx.setFineAmount(finalFine);
            tx.setStatus("Returned");
            transactionRepo.save(tx);
        });

        book.setStatus("Available");
        book.setIssuedTo(null);
        book.setIssuedDate(null);
        book.setDueDate(null);

        return repo.save(book);
    }

    public boolean deleteBook(int id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            return true;
        }
        return false;
    }

    public Book updateBook(int id, Book updatedBook) {
        Book book = getBookById(id);
        book.setTitle(updatedBook.getTitle());
        book.setAuthor(updatedBook.getAuthor());
        book.setGenre(updatedBook.getGenre());
        book.setStatus(updatedBook.getStatus());
        return repo.save(book);
    }

    public List<Book> searchBooks(String query) {
        return repo.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrGenreContainingIgnoreCase(query, query, query);
    }
    
    public List<Book> getOverdueBooks(LocalDate today) {
        return repo.findOverdueBooks(today);
    }
    
    public List<Book> getBooksWithFines() {
        return repo.findBooksWithFines();
    }

    // ---------- Transaction Log Methods ---------- //

    public List<BookTransaction> getAllTransactions() {
        return transactionRepo.findAllByOrderByIssuedDateDesc();
    }

    public List<BookTransaction> getTransactionsByBook(int bookId) {
        return transactionRepo.findByBook_BookIdOrderByIssuedDateDesc(bookId);
    }

    public List<BookTransaction> getTransactionsByMember(int memberId) {
        return transactionRepo.findByMember_MemberIdOrderByIssuedDateDesc(memberId);
    }
}
