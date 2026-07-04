package com.library.management.service;

import com.library.management.dto.request.BookIssueRequest;
import com.library.management.dto.response.BookIssueResponse;
import com.library.management.dto.response.PagedResponse;
import com.library.management.entity.*;
import com.library.management.exception.BusinessException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.mapper.BookIssueMapper;
import com.library.management.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookIssueService {

    private static final int MAX_BOOKS_PER_STUDENT = 5;
    private static final int DEFAULT_ISSUE_DAYS = 14;
    private static final int MAX_RENEW_COUNT = 2;
    private static final int RENEW_DAYS = 7;
    private static final BigDecimal FINE_PER_DAY = new BigDecimal("10.00");

    private static final Logger log = LoggerFactory.getLogger(BookIssueService.class);

    private final BookIssueRepository bookIssueRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final FineRepository fineRepository;
    private final NotificationRepository notificationRepository;
    private final ReservationRepository reservationRepository;
    private final EmailService emailService;
    private final BookIssueMapper bookIssueMapper;

    public BookIssueService(BookIssueRepository bookIssueRepository, BookRepository bookRepository,
                            UserRepository userRepository, FineRepository fineRepository,
                            NotificationRepository notificationRepository,
                            ReservationRepository reservationRepository,
                            EmailService emailService, BookIssueMapper bookIssueMapper) {
        this.bookIssueRepository = bookIssueRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.fineRepository = fineRepository;
        this.notificationRepository = notificationRepository;
        this.reservationRepository = reservationRepository;
        this.emailService = emailService;
        this.bookIssueMapper = bookIssueMapper;
    }

    @Transactional
    public BookIssueResponse issueBook(BookIssueRequest request, Long issuedById) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", request.getBookId()));

        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", request.getStudentId()));

        User issuedBy = userRepository.findById(issuedById)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", issuedById));

        // Validate book availability
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("No available copies of this book");
        }

        // Check student limit
        long currentlyIssued = bookIssueRepository.countByStudentIdAndStatus(
                request.getStudentId(), BookIssue.IssueStatus.ISSUED);
        if (currentlyIssued >= MAX_BOOKS_PER_STUDENT) {
            throw new BusinessException("Student has reached the maximum book limit of " + MAX_BOOKS_PER_STUDENT);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueDate = now.plusDays(DEFAULT_ISSUE_DAYS);

        BookIssue bookIssue = BookIssue.builder()
                .book(book)
                .issuedBy(issuedBy)
                .student(student)
                .issueDate(now)
                .dueDate(dueDate)
                .renewCount(0)
                .status(BookIssue.IssueStatus.ISSUED)
                .finePaid(false)
                .notes(request.getNotes())
                .build();

        bookIssueRepository.save(bookIssue);

        // Update available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        log.info("Book issued: {} to student {} due {}", book.getTitle(), student.getUsername(), dueDate);
        return bookIssueMapper.toResponse(bookIssue);
    }

    @Transactional
    public BookIssueResponse returnBook(Long issueId) {
        BookIssue bookIssue = bookIssueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("BookIssue", "id", issueId));

        if (bookIssue.getStatus() == BookIssue.IssueStatus.RETURNED) {
            throw new BusinessException("Book has already been returned");
        }

        LocalDateTime now = LocalDateTime.now();
        bookIssue.setReturnDate(now);
        bookIssue.setStatus(BookIssue.IssueStatus.RETURNED);

        // Calculate fine if overdue
        if (now.isAfter(bookIssue.getDueDate())) {
            long daysOverdue = ChronoUnit.DAYS.between(bookIssue.getDueDate(), now);
            BigDecimal fineAmount = FINE_PER_DAY.multiply(BigDecimal.valueOf(daysOverdue));

            bookIssue.setFineAmount(fineAmount);

            Fine fine = Fine.builder()
                    .bookIssue(bookIssue)
                    .user(bookIssue.getStudent())
                    .amount(fineAmount)
                    .daysOverdue((int) daysOverdue)
                    .fineDate(now)
                    .status(Fine.FineStatus.PENDING)
                    .description(String.format("Fine for overdue book: %s (ISBN: %s) - %d days overdue",
                            bookIssue.getBook().getTitle(), bookIssue.getBook().getIsbn(), daysOverdue))
                    .build();

            fineRepository.save(fine);
            log.info("Fine of {} applied for overdue book issue {}", fineAmount, issueId);
        }

        bookIssueRepository.save(bookIssue);

        // Update available copies
        Book book = bookIssue.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        // Notify next user in reservation queue if book was reserved
        notifyNextReservationUser(book);

        log.info("Book returned: {} by student {}", bookIssue.getBook().getTitle(), bookIssue.getStudent().getUsername());
        return bookIssueMapper.toResponse(bookIssue);
    }

    @Transactional
    public BookIssueResponse renewBook(Long issueId) {
        BookIssue bookIssue = bookIssueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("BookIssue", "id", issueId));

        if (bookIssue.getRenewCount() >= MAX_RENEW_COUNT) {
            throw new BusinessException("Maximum renewal count of " + MAX_RENEW_COUNT + " reached");
        }

        if (bookIssue.getStatus() != BookIssue.IssueStatus.ISSUED) {
            throw new BusinessException("Book can only be renewed when it is in ISSUED status");
        }

        bookIssue.setRenewCount(bookIssue.getRenewCount() + 1);
        bookIssue.setLastRenewedDate(LocalDateTime.now());
        bookIssue.setDueDate(bookIssue.getDueDate().plusDays(RENEW_DAYS));
        bookIssue.setStatus(BookIssue.IssueStatus.RENEWED);

        bookIssueRepository.save(bookIssue);
        log.info("Book renewed: {} - renewal count: {}", bookIssue.getBook().getTitle(), bookIssue.getRenewCount());
        return bookIssueMapper.toResponse(bookIssue);
    }

    public PagedResponse<BookIssueResponse> getAllIssues(int page, int size, String sortBy, String sortDir) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BookIssue> issues = bookIssueRepository.findAll(pageable);
        return toPagedResponse(issues);
    }

    public PagedResponse<BookIssueResponse> getStudentIssues(Long studentId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BookIssue> issues = bookIssueRepository.findByStudentId(studentId, pageable);
        return toPagedResponse(issues);
    }

    public PagedResponse<BookIssueResponse> searchIssues(String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BookIssue> issues = bookIssueRepository.searchIssues(search, pageable);
        return toPagedResponse(issues);
    }

    public BookIssueResponse getIssueById(Long id) {
        BookIssue bookIssue = bookIssueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BookIssue", "id", id));
        return bookIssueMapper.toResponse(bookIssue);
    }

    public long getCurrentlyIssuedCount(Long studentId) {
        return bookIssueRepository.countByStudentIdAndStatus(studentId, BookIssue.IssueStatus.ISSUED);
    }

    public long getTotalIssuedCount() {
        return bookIssueRepository.countByStatus(BookIssue.IssueStatus.ISSUED);
    }

    public long getOverdueCount() {
        return bookIssueRepository.countOverdueIssues(BookIssue.IssueStatus.ISSUED, LocalDateTime.now());
    }

    /**
     * Notify the next user in the reservation queue that the book is now available.
     */
    private void notifyNextReservationUser(Book book) {
        List<Reservation> activeReservations = reservationRepository
                .findByBookIdAndStatusOrderByQueuePosition(book.getId(), Reservation.ReservationStatus.ACTIVE);

        if (activeReservations.isEmpty()) {
            return;
        }

        Reservation nextReservation = activeReservations.get(0);

        // Skip if notification was already sent (e.g., multiple copies returned)
        if (nextReservation.getNotificationSent() != null && nextReservation.getNotificationSent()) {
            return;
        }

        User user = nextReservation.getUser();

        // Send email notification
        emailService.sendBookAvailableNotification(
                user.getEmail(),
                user.getFullName(),
                book.getTitle()
        );

        // Create in-app notification
        Notification notification = Notification.builder()
                .user(user)
                .title("Book Available: " + book.getTitle())
                .message(String.format(
                        "The book \"%s\" you reserved is now available. Please collect it from the library within 3 days.",
                        book.getTitle()))
                .type(Notification.NotificationType.BOOK_AVAILABLE)
                .sentAt(LocalDateTime.now())
                .isRead(false)
                .build();

        notificationRepository.save(notification);

        // Mark notification as sent on reservation
        nextReservation.setNotificationSent(true);
        reservationRepository.save(nextReservation);

        log.info("Book availability notification sent to user {} for book {}", user.getUsername(), book.getTitle());
    }

    private PagedResponse<BookIssueResponse> toPagedResponse(Page<BookIssue> issues) {
        List<BookIssueResponse> content = issues.getContent().stream()
                .map(bookIssueMapper::toResponse)
                .toList();

        return PagedResponse.<BookIssueResponse>builder()
                .content(content)
                .page(issues.getNumber())
                .size(issues.getSize())
                .totalElements(issues.getTotalElements())
                .totalPages(issues.getTotalPages())
                .first(issues.isFirst())
                .last(issues.isLast())
                .empty(issues.isEmpty())
                .build();
    }
}
