package com.example.library.repository;

import com.example.library.model.BookTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookTransactionRepository extends JpaRepository<BookTransaction, Integer> {

    // All logs, newest first
    List<BookTransaction> findAllByOrderByIssuedDateDesc();

    // Logs for a specific book
    List<BookTransaction> findByBook_BookIdOrderByIssuedDateDesc(int bookId);

    // Logs for a specific member
    List<BookTransaction> findByMember_MemberIdOrderByIssuedDateDesc(int memberId);

    // Find the currently open (Active) transaction for a book when returning it
    Optional<BookTransaction> findByBook_BookIdAndStatus(int bookId, String status);
}
