package com.library.management.controller;

import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.PagedResponse;
import com.library.management.entity.Publisher;
import com.library.management.exception.DuplicateResourceException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.repository.PublisherRepository;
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
@RequestMapping("/api/publishers")
@Tag(name = "Publishers", description = "Publisher management APIs")
public class PublisherController {

    private final PublisherRepository publisherRepository;

    public PublisherController(PublisherRepository publisherRepository) {
        this.publisherRepository = publisherRepository;
    }

    @GetMapping
    @Operation(summary = "Get all publishers")
    public ResponseEntity<ApiResponse<PagedResponse<Publisher>>> getAllPublishers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Publisher> publishers = publisherRepository.findAllNotDeleted(pageable);

        PagedResponse<Publisher> pagedResponse = PagedResponse.<Publisher>builder()
                .content(publishers.getContent())
                .page(publishers.getNumber())
                .size(publishers.getSize())
                .totalElements(publishers.getTotalElements())
                .totalPages(publishers.getTotalPages())
                .first(publishers.isFirst())
                .last(publishers.isLast())
                .empty(publishers.isEmpty())
                .build();

        return ResponseEntity.ok(ApiResponse.success(pagedResponse));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all publishers list")
    public ResponseEntity<ApiResponse<List<Publisher>>> getAllPublishersList() {
        return ResponseEntity.ok(ApiResponse.success(
                publisherRepository.findAll().stream().filter(p -> p.getDeletedAt() == null).toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get publisher by ID")
    public ResponseEntity<ApiResponse<Publisher>> getPublisherById(@PathVariable Long id) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", id));
        return ResponseEntity.ok(ApiResponse.success(publisher));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Create publisher")
    public ResponseEntity<ApiResponse<Publisher>> createPublisher(@Valid @RequestBody Publisher publisher) {
        if (publisherRepository.existsByNameAndDeletedAtIsNull(publisher.getName())) {
            throw new DuplicateResourceException("Publisher", "name", publisher.getName());
        }
        publisher.setCreatedAt(LocalDateTime.now());
        Publisher saved = publisherRepository.save(publisher);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(saved, "Publisher created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Update publisher")
    public ResponseEntity<ApiResponse<Publisher>> updatePublisher(
            @PathVariable Long id, @Valid @RequestBody Publisher publisherDetails) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", id));

        if (!publisher.getName().equals(publisherDetails.getName())
                && publisherRepository.existsByNameAndDeletedAtIsNull(publisherDetails.getName())) {
            throw new DuplicateResourceException("Publisher", "name", publisherDetails.getName());
        }

        publisher.setName(publisherDetails.getName());
        publisher.setAddress(publisherDetails.getAddress());
        publisher.setCity(publisherDetails.getCity());
        publisher.setState(publisherDetails.getState());
        publisher.setCountry(publisherDetails.getCountry());
        publisher.setZipCode(publisherDetails.getZipCode());
        publisher.setPhone(publisherDetails.getPhone());
        publisher.setEmail(publisherDetails.getEmail());
        publisher.setWebsite(publisherDetails.getWebsite());

        Publisher saved = publisherRepository.save(publisher);
        return ResponseEntity.ok(ApiResponse.success(saved, "Publisher updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete publisher")
    public ResponseEntity<ApiResponse<Void>> deletePublisher(@PathVariable Long id) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", id));
        publisher.setDeletedAt(LocalDateTime.now());
        publisher.setActive(false);
        publisherRepository.save(publisher);
        return ResponseEntity.ok(ApiResponse.success(null, "Publisher deleted successfully"));
    }
}
