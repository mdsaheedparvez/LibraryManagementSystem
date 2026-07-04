package com.library.management.controller;

import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.PagedResponse;
import com.library.management.entity.Author;
import com.library.management.exception.DuplicateResourceException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.repository.AuthorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/authors")
@Tag(name = "Authors", description = "Author management APIs")
public class AuthorController {

    private final AuthorRepository authorRepository;

    public AuthorController(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @GetMapping
    @Operation(summary = "Get all authors")
    public ResponseEntity<ApiResponse<PagedResponse<Author>>> getAllAuthors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Author> authors = authorRepository.findAllNotDeleted(pageable);

        PagedResponse<Author> pagedResponse = PagedResponse.<Author>builder()
                .content(authors.getContent())
                .page(authors.getNumber())
                .size(authors.getSize())
                .totalElements(authors.getTotalElements())
                .totalPages(authors.getTotalPages())
                .first(authors.isFirst())
                .last(authors.isLast())
                .empty(authors.isEmpty())
                .build();

        return ResponseEntity.ok(ApiResponse.success(pagedResponse));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all authors list (no pagination)")
    public ResponseEntity<ApiResponse<List<Author>>> getAllAuthorsList() {
        return ResponseEntity.ok(ApiResponse.success(
                authorRepository.findAll().stream().filter(a -> a.getDeletedAt() == null).toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get author by ID")
    public ResponseEntity<ApiResponse<Author>> getAuthorById(@PathVariable Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", id));
        return ResponseEntity.ok(ApiResponse.success(author));
    }

    @GetMapping("/search")
    @Operation(summary = "Search authors")
    public ResponseEntity<ApiResponse<PagedResponse<Author>>> searchAuthors(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Author> authors = authorRepository.searchAuthors(query, pageable);

        PagedResponse<Author> pagedResponse = PagedResponse.<Author>builder()
                .content(authors.getContent())
                .page(authors.getNumber())
                .size(authors.getSize())
                .totalElements(authors.getTotalElements())
                .totalPages(authors.getTotalPages())
                .first(authors.isFirst())
                .last(authors.isLast())
                .empty(authors.isEmpty())
                .build();

        return ResponseEntity.ok(ApiResponse.success(pagedResponse));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Create author")
    public ResponseEntity<ApiResponse<Author>> createAuthor(@Valid @RequestBody Author author) {
        if (authorRepository.existsByNameAndDeletedAtIsNull(author.getName())) {
            throw new DuplicateResourceException("Author", "name", author.getName());
        }
        author.setCreatedAt(LocalDateTime.now());
        author.setUpdatedAt(LocalDateTime.now());
        Author saved = authorRepository.save(author);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(saved, "Author created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Update author")
    public ResponseEntity<ApiResponse<Author>> updateAuthor(@PathVariable Long id, @Valid @RequestBody Author authorDetails) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", id));

        if (!author.getName().equals(authorDetails.getName())
                && authorRepository.existsByNameAndDeletedAtIsNull(authorDetails.getName())) {
            throw new DuplicateResourceException("Author", "name", authorDetails.getName());
        }

        author.setName(authorDetails.getName());
        author.setBiography(authorDetails.getBiography());
        author.setBirthDate(authorDetails.getBirthDate());
        author.setNationality(authorDetails.getNationality());
        author.setEmail(authorDetails.getEmail());
        author.setPhone(authorDetails.getPhone());
        author.setWebsite(authorDetails.getWebsite());

        Author saved = authorRepository.save(author);
        return ResponseEntity.ok(ApiResponse.success(saved, "Author updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete author")
    public ResponseEntity<ApiResponse<Void>> deleteAuthor(@PathVariable Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", id));
        author.setDeletedAt(LocalDateTime.now());
        author.setActive(false);
        authorRepository.save(author);
        return ResponseEntity.ok(ApiResponse.success(null, "Author deleted successfully"));
    }
}
