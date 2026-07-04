package com.library.management.controller;

import com.library.management.dto.request.BookIssueRequest;
import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.BookIssueResponse;
import com.library.management.dto.response.PagedResponse;
import com.library.management.security.UserPrincipal;
import com.library.management.service.BookIssueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/issue")
@Tag(name = "Book Issues", description = "Book issue and return management APIs")
public class BookIssueController {

    private final BookIssueService bookIssueService;

    public BookIssueController(BookIssueService bookIssueService) {
        this.bookIssueService = bookIssueService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Issue a book", description = "Issue a book to a student")
    public ResponseEntity<ApiResponse<BookIssueResponse>> issueBook(
            @Valid @RequestBody BookIssueRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        BookIssueResponse response = bookIssueService.issueBook(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Book issued successfully"));
    }

    @PostMapping("/return/{issueId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Return a book")
    public ResponseEntity<ApiResponse<BookIssueResponse>> returnBook(@PathVariable Long issueId) {
        BookIssueResponse response = bookIssueService.returnBook(issueId);
        return ResponseEntity.ok(ApiResponse.success(response, "Book returned successfully"));
    }

    @PostMapping("/renew/{issueId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Renew a book")
    public ResponseEntity<ApiResponse<BookIssueResponse>> renewBook(@PathVariable Long issueId) {
        BookIssueResponse response = bookIssueService.renewBook(issueId);
        return ResponseEntity.ok(ApiResponse.success(response, "Book renewed successfully"));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Get all issues")
    public ResponseEntity<ApiResponse<PagedResponse<BookIssueResponse>>> getAllIssues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "issueDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.success(
                bookIssueService.getAllIssues(page, size, sortBy, sortDir)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search issues")
    public ResponseEntity<ApiResponse<PagedResponse<BookIssueResponse>>> searchIssues(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(bookIssueService.searchIssues(query, page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get issue by ID")
    public ResponseEntity<ApiResponse<BookIssueResponse>> getIssueById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(bookIssueService.getIssueById(id)));
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get student issues", description = "Get all issues for a specific student")
    public ResponseEntity<ApiResponse<PagedResponse<BookIssueResponse>>> getStudentIssues(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(bookIssueService.getStudentIssues(studentId, page, size)));
    }

    @GetMapping("/count/{studentId}")
    @Operation(summary = "Get currently issued count for student")
    public ResponseEntity<ApiResponse<Long>> getCurrentlyIssuedCount(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.success(bookIssueService.getCurrentlyIssuedCount(studentId)));
    }

    @GetMapping("/overdue/count")
    @Operation(summary = "Get overdue count")
    public ResponseEntity<ApiResponse<Long>> getOverdueCount() {
        return ResponseEntity.ok(ApiResponse.success(bookIssueService.getOverdueCount()));
    }
}
