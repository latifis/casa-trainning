package com.example.casatrainning.controller;

import com.example.casatrainning.usecase.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/search")
    public ResponseEntity<String> searchBooks(@RequestParam("query") String query) {
        String response = bookService.searchBooks(query);
        return ResponseEntity.ok(response);
    }
}
