package com.example.library.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.library.model.Book;
import com.example.library.repository.BookRepository;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookRepository repo;

    @PostMapping("/add")
    public Book addBook(@RequestBody Book book) {
        return repo.save(book);
    }

    @GetMapping("/all")
    public List<Book> getAllBooks() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Book getBook(@PathVariable int id) {
        return repo.findById(id).orElse(null);
    }
    @PutMapping("/issue/{id}")
    public Book issueBook(@PathVariable int id) {
        Book book = repo.findById(id).orElse(null);
        if (book != null) {
            book.setStatus("Issued");
            return repo.save(book);
        }
        return null;
    }
    @PutMapping("/return/{id}")
    public Book returnBook(@PathVariable int id) {
        Book book = repo.findById(id).orElse(null);
        if (book != null) {
            book.setStatus("Available");
            return repo.save(book);
        }
        return null;
    }
    @DeleteMapping("/delete/{id}")
    public String deleteBook(@PathVariable int id) {
        repo.deleteById(id);
        return "Book deleted";
    }
}
