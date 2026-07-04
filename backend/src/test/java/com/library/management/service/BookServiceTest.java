package com.library.management.service;

import com.library.management.dto.request.BookRequest;
import com.library.management.dto.response.BookResponse;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private AuthorRepository authorRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private PublisherRepository publisherRepository;
    @Mock
    private BookMapper bookMapper;
    @Mock
    private FileUploadUtil fileUploadUtil;

    @InjectMocks
    private BookService bookService;

    private Book book;
    private BookRequest bookRequest;
    private BookResponse bookResponse;
    private Author author;
    private Category category;
    private Publisher publisher;

    @BeforeEach
    void setUp() {
        author = Author.builder().id(1L).name("Test Author").build();
        category = Category.builder().id(1L).name("Fiction").build();
        publisher = Publisher.builder().id(1L).name("Test Publisher").build();

        book = Book.builder()
                .id(1L)
                .isbn("9781234567890")
                .title("Test Book")
                .author(author)
                .category(category)
                .publisher(publisher)
                .language("English")
                .price(new BigDecimal("29.99"))
                .quantity(5)
                .availableCopies(5)
                .active(true)
                .build();

        bookRequest = BookRequest.builder()
                .isbn("9781234567890")
                .title("Test Book")
                .authorId(1L)
                .categoryId(1L)
                .publisherId(1L)
                .language("English")
                .price(new BigDecimal("29.99"))
                .quantity(5)
                .build();

        bookResponse = BookResponse.builder()
                .id(1L)
                .isbn("9781234567890")
                .title("Test Book")
                .authorName("Test Author")
                .categoryName("Fiction")
                .publisherName("Test Publisher")
                .build();
    }

    @Test
    void getBookById_ShouldReturnBookResponse_WhenBookExists() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookMapper.toResponse(book)).thenReturn(bookResponse);

        BookResponse result = bookService.getBookById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Book");
        verify(bookRepository).findById(1L);
    }

    @Test
    void getBookById_ShouldThrowException_WhenBookNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Book not found");
    }

    @Test
    void createBook_ShouldThrowException_WhenIsbnExists() {
        when(bookRepository.existsByIsbn("9781234567890")).thenReturn(true);

        assertThatThrownBy(() -> bookService.createBook(bookRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void createBook_ShouldSaveBook_WhenValidRequest() {
        when(bookRepository.existsByIsbn("9781234567890")).thenReturn(false);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(publisherRepository.findById(1L)).thenReturn(Optional.of(publisher));
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(bookMapper.toResponse(any(Book.class))).thenReturn(bookResponse);

        BookResponse result = bookService.createBook(bookRequest);

        assertThat(result).isNotNull();
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void deleteBook_ShouldSetDeletedAt() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        bookService.deleteBook(1L);

        assertThat(book.getDeletedAt()).isNotNull();
        assertThat(book.isActive()).isFalse();
        verify(bookRepository).save(book);
    }
}
