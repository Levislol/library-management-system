package com.example.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.library.model.Book;
import java.time.LocalDate;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Integer> {
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrGenreContainingIgnoreCase(String title, String author, String genre);

    @Query("SELECT b FROM Book b WHERE b.dueDate < :today AND b.status = 'Issued'")
    List<Book> findOverdueBooks(@Param("today") LocalDate today);

    @Query("SELECT b FROM Book b WHERE b.fineAmount > 0")
    List<Book> findBooksWithFines();
}