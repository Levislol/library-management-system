package com.example.library;

import com.example.library.model.Book;
import com.example.library.model.BookTransaction;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BookTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Runs once on startup.
 * For any book currently in "Issued" state with no Active transaction log entry,
 * this creates a backfill entry so the Logs tab shows historical data immediately.
 */
@Component
public class TransactionMigrator implements CommandLineRunner {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookTransactionRepository transactionRepository;

    @Override
    public void run(String... args) {
        List<Book> issuedBooks = bookRepository.findAll().stream()
                .filter(b -> "Issued".equals(b.getStatus()) && b.getIssuedTo() != null)
                .toList();

        for (Book book : issuedBooks) {
            boolean alreadyLogged = transactionRepository
                    .findByBook_BookIdAndStatus(book.getBookId(), "Active")
                    .isPresent();

            if (!alreadyLogged) {
                BookTransaction tx = new BookTransaction();
                tx.setBook(book);
                tx.setMember(book.getIssuedTo());
                tx.setIssuedDate(book.getIssuedDate() != null ? book.getIssuedDate() : LocalDate.now());
                tx.setDueDate(book.getDueDate());
                tx.setFineAmount(0);
                tx.setStatus("Active");
                transactionRepository.save(tx);
                System.out.println("LOG: Backfilled transaction for Book #"
                        + book.getBookId() + " → " + book.getIssuedTo().getName());
            }
        }
    }
}
