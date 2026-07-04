package com.library.management.controller;

import com.library.management.dto.request.BookRequest;
import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.BookResponse;
import com.library.management.dto.response.PagedResponse;
import com.library.management.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "Book management APIs")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    @Operation(summary = "Get all books", description = "Get paginated list of books")
    public ResponseEntity<ApiResponse<PagedResponse<BookResponse>>> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PagedResponse<BookResponse> books = bookService.getAllBooks(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(books));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get book by ID")
    public ResponseEntity<ApiResponse<BookResponse>> getBookById(@PathVariable Long id) {
        BookResponse book = bookService.getBookById(id);
        return ResponseEntity.ok(ApiResponse.success(book));
    }

    @GetMapping("/search")
    @Operation(summary = "Search books", description = "Search books by title, ISBN, author, or publisher")
    public ResponseEntity<ApiResponse<PagedResponse<BookResponse>>> searchBooks(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<BookResponse> books = bookService.searchBooks(query, page, size);
        return ResponseEntity.ok(ApiResponse.success(books));
    }

    @GetMapping("/available")
    @Operation(summary = "Get available books", description = "Get books with available copies")
    public ResponseEntity<ApiResponse<PagedResponse<BookResponse>>> getAvailableBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<BookResponse> books = bookService.getAvailableBooks(page, size);
        return ResponseEntity.ok(ApiResponse.success(books));
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Get search suggestions", description = "Get book title suggestions for search")
    public ResponseEntity<ApiResponse<java.util.List<String>>> getSuggestions(@RequestParam String query) {
        return ResponseEntity.ok(ApiResponse.success(bookService.getSearchSuggestions(query)));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get recent books")
    public ResponseEntity<ApiResponse<java.util.List<BookResponse>>> getRecentBooks(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(ApiResponse.success(bookService.getRecentBooks(limit)));
    }

    @PostMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_JSON_VALUE})
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Create book", description = "Create a new book entry")
    public ResponseEntity<ApiResponse<BookResponse>> createBook(@Valid @ModelAttribute BookRequest request) {
        BookResponse book = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(book, "Book created successfully"));
    }

    @PutMapping(value = "/{id}", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_JSON_VALUE})
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Update book")
    public ResponseEntity<ApiResponse<BookResponse>> updateBook(
            @PathVariable Long id, @Valid @ModelAttribute BookRequest request) {
        BookResponse book = bookService.updateBook(id, request);
        return ResponseEntity.ok(ApiResponse.success(book, "Book updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete book", description = "Soft delete a book")
    public ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Book deleted successfully"));
    }
}
