package com.library.management.service;

import com.library.management.dto.request.BookRequest;
import com.library.management.dto.response.BookResponse;
import com.library.management.dto.response.PagedResponse;
import com.library.management.entity.Author;
import com.library.management.entity.Book;
import com.library.management.entity.Category;
import com.library.management.entity.Publisher;
import com.library.management.exception.DuplicateResourceException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.mapper.BookMapper;
import com.library.management.repository.AuthorRepository;
import com.library.management.repository.BookRepository;
import com.library.management.repository.CategoryRepository;
import com.library.management.repository.PublisherRepository;
import com.library.management.util.FileUploadUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final PublisherRepository publisherRepository;
    private final BookMapper bookMapper;
    private final FileUploadUtil fileUploadUtil;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository,
                       CategoryRepository categoryRepository, PublisherRepository publisherRepository,
                       BookMapper bookMapper, FileUploadUtil fileUploadUtil) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.publisherRepository = publisherRepository;
        this.bookMapper = bookMapper;
        this.fileUploadUtil = fileUploadUtil;
    }

    @Cacheable(value = "books", key = "#page + '-' + #size + '-' + #sortBy + '-' + #sortDir")
    @Transactional(readOnly = true)
    public PagedResponse<BookResponse> getAllBooks(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Book> books = bookRepository.findAllNotDeleted(pageable);
        return toPagedResponse(books);
    }

    @Cacheable(value = "books", key = "#id")
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
        return bookMapper.toResponse(book);
    }

    public Book getBookEntityById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
    }

    @Transactional
    @CacheEvict(value = "books", allEntries = true)
    public BookResponse createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateResourceException("Book", "ISBN", request.getIsbn());
        }

        Author author = authorRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", request.getAuthorId()));
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
        Publisher publisher = publisherRepository.findById(request.getPublisherId())
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", request.getPublisherId()));

        String coverImage = null;
        if (request.getCoverImage() != null && !request.getCoverImage().isEmpty()) {
            coverImage = fileUploadUtil.uploadFile(request.getCoverImage(), "books");
        }

        Book book = Book.builder()
                .isbn(request.getIsbn())
                .title(request.getTitle())
                .author(author)
                .publisher(publisher)
                .category(category)
                .language(request.getLanguage())
                .edition(request.getEdition())
                .price(request.getPrice())
                .shelfNumber(request.getShelfNumber())
                .quantity(request.getQuantity())
                .availableCopies(request.getQuantity())
                .reservedCopies(0)
                .description(request.getDescription())
                .coverImage(coverImage)
                .publicationYear(request.getPublicationYear())
                .pageCount(request.getPageCount())
                .active(true)
                .build();

        bookRepository.save(book);
        log.info("Book created: {} (ISBN: {})", book.getTitle(), book.getIsbn());
        return bookMapper.toResponse(book);
    }

    @Transactional
    @CacheEvict(value = "books", allEntries = true)
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));

        // Check ISBN uniqueness if changed
        if (!book.getIsbn().equals(request.getIsbn()) && bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateResourceException("Book", "ISBN", request.getIsbn());
        }

        Author author = authorRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", request.getAuthorId()));
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
        Publisher publisher = publisherRepository.findById(request.getPublisherId())
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", request.getPublisherId()));

        // Handle cover image update
        if (request.getCoverImage() != null && !request.getCoverImage().isEmpty()) {
            if (book.getCoverImage() != null) {
                fileUploadUtil.deleteFile(book.getCoverImage());
            }
            String coverImage = fileUploadUtil.uploadFile(request.getCoverImage(), "books");
            book.setCoverImage(coverImage);
        }

        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(author);
        book.setPublisher(publisher);
        book.setCategory(category);
        book.setLanguage(request.getLanguage());
        book.setEdition(request.getEdition());
        book.setPrice(request.getPrice());
        book.setShelfNumber(request.getShelfNumber());

        int quantityDiff = request.getQuantity() - book.getQuantity();
        book.setQuantity(request.getQuantity());
        book.setAvailableCopies(book.getAvailableCopies() + quantityDiff);

        book.setDescription(request.getDescription());
        book.setPublicationYear(request.getPublicationYear());
        book.setPageCount(request.getPageCount());

        bookRepository.save(book);
        log.info("Book updated: {} (ISBN: {})", book.getTitle(), book.getIsbn());
        return bookMapper.toResponse(book);
    }

    @Transactional
    @CacheEvict(value = "books", allEntries = true)
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
        book.setDeletedAt(LocalDateTime.now());
        book.setActive(false);
        bookRepository.save(book);
        log.info("Book soft deleted: {} (ISBN: {})", book.getTitle(), book.getIsbn());
    }

    @Transactional(readOnly = true)
    public PagedResponse<BookResponse> searchBooks(String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Book> books = bookRepository.searchBooks(search, pageable);
        return toPagedResponse(books);
    }

    @Cacheable(value = "books", key = "'available' + #page + '-' + #size")
    @Transactional(readOnly = true)
    public PagedResponse<BookResponse> getAvailableBooks(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Book> books = bookRepository.findAvailableBooks(pageable);
        return toPagedResponse(books);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getRecentBooks(int limit) {
        return bookRepository.findRecentBooks(PageRequest.of(0, limit))
                .stream().map(bookMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<String> getSearchSuggestions(String query) {
        return bookRepository.findSuggestions(query, PageRequest.of(0, 10))
                .stream().map(Book::getTitle).toList();
    }

    public long getTotalBookCount() {
        return bookRepository.countByDeletedAtIsNullAndActiveTrue();
    }

    private PagedResponse<BookResponse> toPagedResponse(Page<Book> books) {
        List<BookResponse> content = books.getContent().stream()
                .map(bookMapper::toResponse)
                .toList();

        return PagedResponse.<BookResponse>builder()
                .content(content)
                .page(books.getNumber())
                .size(books.getSize())
                .totalElements(books.getTotalElements())
                .totalPages(books.getTotalPages())
                .first(books.isFirst())
                .last(books.isLast())
                .empty(books.isEmpty())
                .build();
    }
}
