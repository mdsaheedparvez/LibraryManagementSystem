package com.library.management.service;

import com.library.management.dto.request.BookIssueRequest;
import com.library.management.dto.response.BookIssueResponse;
import com.library.management.entity.*;
import com.library.management.exception.BusinessException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.mapper.BookIssueMapper;
import com.library.management.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookIssueServiceTest {

    @Mock
    private BookIssueRepository bookIssueRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FineRepository fineRepository;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private BookIssueMapper bookIssueMapper;

    @InjectMocks
    private BookIssueService bookIssueService;

    private Book book;
    private User student;
    private User librarian;
    private BookIssueRequest request;

    @BeforeEach
    void setUp() {
        Role studentRole = Role.builder().id(1L).name(Role.RoleType.ROLE_STUDENT).build();

        student = User.builder()
                .id(2L)
                .username("student1")
                .email("student@test.com")
                .firstName("John")
                .lastName("Doe")
                .enabled(true)
                .roles(Set.of(studentRole))
                .build();

        librarian = User.builder()
                .id(3L)
                .username("librarian1")
                .email("lib@test.com")
                .firstName("Jane")
                .lastName("Smith")
                .enabled(true)
                .build();

        book = Book.builder()
                .id(1L)
                .isbn("9781234567890")
                .title("Test Book")
                .quantity(5)
                .availableCopies(3)
                .active(true)
                .build();

        request = BookIssueRequest.builder()
                .bookId(1L)
                .studentId(2L)
                .notes("Test issue")
                .build();
    }

    @Test
    void issueBook_ShouldCreateIssue_WhenValidRequest() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(userRepository.findById(3L)).thenReturn(Optional.of(librarian));
        when(bookIssueRepository.countByStudentIdAndStatus(2L, BookIssue.IssueStatus.ISSUED)).thenReturn(0L);
        when(bookIssueRepository.save(any(BookIssue.class))).thenAnswer(i -> i.getArgument(0));
        when(bookIssueMapper.toResponse(any(BookIssue.class))).thenReturn(BookIssueResponse.builder().build());

        BookIssueResponse response = bookIssueService.issueBook(request, 3L);

        assertThat(response).isNotNull();
        verify(bookIssueRepository).save(any(BookIssue.class));
        assertThat(book.getAvailableCopies()).isEqualTo(2);
    }

    @Test
    void issueBook_ShouldThrowException_WhenNoAvailableCopies() {
        book.setAvailableCopies(0);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(userRepository.findById(3L)).thenReturn(Optional.of(librarian));

        assertThatThrownBy(() -> bookIssueService.issueBook(request, 3L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("No available copies");
    }

    @Test
    void issueBook_ShouldThrowException_WhenStudentAtMaxLimit() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(userRepository.findById(3L)).thenReturn(Optional.of(librarian));
        when(bookIssueRepository.countByStudentIdAndStatus(2L, BookIssue.IssueStatus.ISSUED)).thenReturn(5L);

        assertThatThrownBy(() -> bookIssueService.issueBook(request, 3L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("maximum book limit");
    }

    @Test
    void issueBook_ShouldThrowException_WhenBookNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        BookIssueRequest invalidRequest = BookIssueRequest.builder().bookId(99L).studentId(2L).build();

        assertThatThrownBy(() -> bookIssueService.issueBook(invalidRequest, 3L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void returnBook_ShouldUpdateStatusAndIncrementAvailableCopies() {
        BookIssue bookIssue = BookIssue.builder()
                .id(1L)
                .book(book)
                .student(student)
                .issuedBy(librarian)
                .issueDate(java.time.LocalDateTime.now().minusDays(7))
                .dueDate(java.time.LocalDateTime.now().minusDays(1))
                .status(BookIssue.IssueStatus.ISSUED)
                .build();

        when(bookIssueRepository.findById(1L)).thenReturn(Optional.of(bookIssue));
        when(bookIssueRepository.save(any(BookIssue.class))).thenReturn(bookIssue);
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        // Mock no active reservations to avoid notifyNextReservationUser side effects
        when(reservationRepository.findByBookIdAndStatusOrderByQueuePosition(any(), any())).thenReturn(java.util.Collections.emptyList());
        when(bookIssueMapper.toResponse(any(BookIssue.class))).thenReturn(BookIssueResponse.builder().build());

        BookIssueResponse response = bookIssueService.returnBook(1L);

        assertThat(response).isNotNull();
        assertThat(bookIssue.getStatus()).isEqualTo(BookIssue.IssueStatus.RETURNED);
        assertThat(bookIssue.getReturnDate()).isNotNull();
        assertThat(book.getAvailableCopies()).isEqualTo(4);
    }
}
