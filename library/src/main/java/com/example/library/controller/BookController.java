package com.example.library.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.example.library.model.Book;
import com.example.library.service.BookService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService service;

    @PostMapping("/add")
    public Book addBook(@Valid @RequestBody Book book) {
        return service.addBook(book);
    }

    @GetMapping("/all")
    public List<Book> getAllBooks() {
        return service.getAllBooks();
    }

    @GetMapping("/{id}")
    public Book getBook(@PathVariable int id) {
        return service.getBookById(id);
    }

    @PutMapping("/issue/{id}")
    public Book issueBook(@PathVariable int id, @RequestParam int memberId) {
        return service.issueBook(id, memberId);
    }

    @PutMapping("/return/{id}")
    public Book returnBook(@PathVariable int id) {
        return service.returnBook(id);
    }

    @DeleteMapping("/delete/{id}")
    public String deleteBook(@PathVariable int id) {
        if (service.deleteBook(id)) {
            return "Book deleted";
        }
        return "Book not found";
    }

    @PutMapping("/update/{id}")
    public Book updateBook(@PathVariable int id, @Valid @RequestBody Book book) {
        return service.updateBook(id, book);
    }

    @GetMapping("/search")
    public List<Book> searchBooks(@RequestParam String query) {
        return service.searchBooks(query);
    }

    @GetMapping("/overdue")
    public List<Book> getOverdueBooks() {
        return service.getOverdueBooks(LocalDate.now());
    }

    @GetMapping("/fines")
    public List<Book> getBooksWithFines() {
        return service.getBooksWithFines();
    }
}
