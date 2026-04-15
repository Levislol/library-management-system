package com.example.library.controller;

import com.example.library.model.BookTransaction;
import com.example.library.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private BookService bookService;

    @GetMapping("/all")
    public List<BookTransaction> getAllTransactions() {
        return bookService.getAllTransactions();
    }

    @GetMapping("/book/{bookId}")
    public List<BookTransaction> getTransactionsByBook(@PathVariable int bookId) {
        return bookService.getTransactionsByBook(bookId);
    }

    @GetMapping("/member/{memberId}")
    public List<BookTransaction> getTransactionsByMember(@PathVariable int memberId) {
        return bookService.getTransactionsByMember(memberId);
    }
}
