package org.example.library.controller;


import jakarta.validation.Valid;
import org.example.library.common.ApiResponse;
import org.example.library.dto.BookRequest;
import org.example.library.dto.PageResult;
import org.example.library.entity.Book;
import org.example.library.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ApiResponse<PageResult<Book>> List(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String category) {
        return ApiResponse.success(bookService.page(page, size, title, category));
    }

    @PostMapping
    public ApiResponse<Book> create(@Valid @RequestBody BookRequest request) {
        return ApiResponse.success(bookService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Book> update(@Valid @PathVariable Long id, @RequestBody BookRequest request) {
        return ApiResponse.success(bookService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Book> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ApiResponse.success(null);

    }
}


