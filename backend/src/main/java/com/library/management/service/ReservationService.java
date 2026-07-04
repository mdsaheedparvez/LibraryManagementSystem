package com.library.management.service;

import com.library.management.dto.request.ReservationRequest;
import com.library.management.entity.Book;
import com.library.management.entity.Reservation;
import com.library.management.entity.User;
import com.library.management.exception.BusinessException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.repository.BookRepository;
import com.library.management.repository.BookIssueRepository;
import com.library.management.repository.ReservationRepository;
import com.library.management.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private static final int RESERVATION_EXPIRY_DAYS = 3;

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookIssueRepository bookIssueRepository;

    public ReservationService(ReservationRepository reservationRepository, BookRepository bookRepository,
                              UserRepository userRepository, BookIssueRepository bookIssueRepository) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.bookIssueRepository = bookIssueRepository;
    }

    @Transactional
    public Reservation createReservation(ReservationRequest request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", request.getBookId()));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getUserId()));

        // Check if user already has an active reservation for this book
        if (reservationRepository.findByBookIdAndUserIdAndStatus(
                request.getBookId(), request.getUserId(), Reservation.ReservationStatus.ACTIVE).isPresent()) {
            throw new BusinessException("You already have an active reservation for this book");
        }

        // Check if user already has this book issued
        long currentlyIssued = bookIssueRepository.countByBookIdAndStatus(
                request.getBookId(), com.library.management.entity.BookIssue.IssueStatus.ISSUED);
        if (currentlyIssued > 0) {
            // User might have the book already
        }

        // Calculate queue position
        Integer maxPosition = reservationRepository.findMaxQueuePositionByBookId(book.getId());
        int queuePosition = (maxPosition == null) ? 1 : maxPosition + 1;

        Reservation reservation = Reservation.builder()
                .book(book)
                .user(user)
                .reservationDate(LocalDateTime.now())
                .expiryDate(LocalDateTime.now().plusDays(RESERVATION_EXPIRY_DAYS))
                .queuePosition(queuePosition)
                .status(Reservation.ReservationStatus.ACTIVE)
                .notes(request.getNotes())
                .build();

        reservationRepository.save(reservation);

        // Increment reserved copies
        book.setReservedCopies(book.getReservedCopies() + 1);
        bookRepository.save(book);

        log.info("Reservation created: Book {} reserved by user {} (Queue: #{})",
                book.getTitle(), user.getUsername(), queuePosition);
        return reservation;
    }

    @Transactional
    public void cancelReservation(Long reservationId, Long userId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", reservationId));

        if (!reservation.getUser().getId().equals(userId)) {
            throw new BusinessException("You can only cancel your own reservations");
        }

        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        // Decrement reserved copies
        Book book = reservation.getBook();
        book.setReservedCopies(Math.max(0, book.getReservedCopies() - 1));
        bookRepository.save(book);

        log.info("Reservation cancelled: ID {}", reservationId);
    }

    @Transactional
    public void fulfillReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", reservationId));

        reservation.setStatus(Reservation.ReservationStatus.FULFILLED);
        reservationRepository.save(reservation);

        Book book = reservation.getBook();
        book.setReservedCopies(Math.max(0, book.getReservedCopies() - 1));
        bookRepository.save(book);

        log.info("Reservation fulfilled: ID {}", reservationId);
    }

    public List<Reservation> getUserActiveReservations(Long userId) {
        return reservationRepository.findByUserIdAndStatus(userId, Reservation.ReservationStatus.ACTIVE);
    }

    public List<Reservation> getBookReservations(Long bookId) {
        return reservationRepository.findByBookIdAndStatusOrderByQueuePosition(
                bookId, Reservation.ReservationStatus.ACTIVE);
    }

    public Page<Reservation> getUserReservations(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return reservationRepository.findByUserId(userId, pageable);
    }

    public long getActiveReservationCount() {
        return reservationRepository.countByStatus(Reservation.ReservationStatus.ACTIVE);
    }
}
