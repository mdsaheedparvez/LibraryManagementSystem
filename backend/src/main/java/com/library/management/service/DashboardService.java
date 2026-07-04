package com.library.management.service;

import com.library.management.dto.response.DashboardResponse;
import com.library.management.entity.BookIssue;
import com.library.management.entity.Fine;
import com.library.management.entity.Role;
import com.library.management.repository.*;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {

    private final BookRepository bookRepository;
    private final BookIssueRepository bookIssueRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final FineRepository fineRepository;

    public DashboardService(BookRepository bookRepository, BookIssueRepository bookIssueRepository,
                            ReservationRepository reservationRepository, UserRepository userRepository,
                            FineRepository fineRepository) {
        this.bookRepository = bookRepository;
        this.bookIssueRepository = bookIssueRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.fineRepository = fineRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardData() {
        long totalBooks = bookRepository.countByDeletedAtIsNullAndActiveTrue();
        long availableBooks = bookRepository.countTotalAvailableCopies();
        long issuedBooks = bookIssueRepository.countByStatus(BookIssue.IssueStatus.ISSUED);
        long reservedBooks = reservationRepository.countByStatus(
                com.library.management.entity.Reservation.ReservationStatus.ACTIVE);
        long overdueBooks = bookIssueRepository.countOverdueIssues(
                BookIssue.IssueStatus.ISSUED, LocalDateTime.now());
        long totalStudents = userRepository.countByRole(Role.RoleType.ROLE_STUDENT);
        long totalLibrarians = userRepository.countByRole(Role.RoleType.ROLE_LIBRARIAN);
        BigDecimal fineCollected = fineRepository.sumAmountByStatus(Fine.FineStatus.PAID);

        List<DashboardResponse.MonthlyIssueData> monthlyIssues = getMonthlyIssues();
        List<DashboardResponse.CategoryDistribution> categoryDistribution = getCategoryDistribution();
        List<DashboardResponse.TopBorrowedBook> topBorrowedBooks = getTopBorrowedBooks();

        return DashboardResponse.builder()
                .totalBooks(totalBooks)
                .availableBooks(availableBooks)
                .issuedBooks(issuedBooks)
                .reservedBooks(reservedBooks)
                .overdueBooks(overdueBooks)
                .totalStudents(totalStudents)
                .totalLibrarians(totalLibrarians)
                .fineCollected(fineCollected)
                .monthlyIssues(monthlyIssues)
                .categoryDistribution(categoryDistribution)
                .topBorrowedBooks(topBorrowedBooks)
                .build();
    }

    private List<DashboardResponse.MonthlyIssueData> getMonthlyIssues() {
        LocalDateTime sixMonthsAgo = LocalDateTime.now().minusMonths(6);
        List<Object[]> results = bookIssueRepository.getMonthlyIssueStats(sixMonthsAgo);
        List<DashboardResponse.MonthlyIssueData> data = new ArrayList<>();

        for (Object[] row : results) {
            data.add(DashboardResponse.MonthlyIssueData.builder()
                    .year(((Number) row[1]).intValue())
                    .month(((Number) row[0]).intValue())
                    .count(((Number) row[2]).longValue())
                    .build());
        }
        return data;
    }

    private List<DashboardResponse.CategoryDistribution> getCategoryDistribution() {
        long total = bookRepository.countByDeletedAtIsNullAndActiveTrue();
        if (total == 0) return List.of();

        return bookRepository.findAll()
                .stream()
                .filter(b -> b.getDeletedAt() == null)
                .collect(java.util.stream.Collectors.groupingBy(
                        b -> b.getCategory().getName(),
                        java.util.stream.Collectors.counting()))
                .entrySet().stream()
                .map(entry -> DashboardResponse.CategoryDistribution.builder()
                        .categoryName(entry.getKey())
                        .count(entry.getValue())
                        .percentage((double) entry.getValue() / total * 100)
                        .build())
                .toList();
    }

    private List<DashboardResponse.TopBorrowedBook> getTopBorrowedBooks() {
        List<Object[]> results = bookIssueRepository.findTopBorrowedBooks(PageRequest.of(0, 10));
        List<DashboardResponse.TopBorrowedBook> books = new ArrayList<>();

        for (Object[] row : results) {
            books.add(DashboardResponse.TopBorrowedBook.builder()
                    .bookId((Long) row[0])
                    .bookTitle((String) row[1])
                    .isbn((String) row[2])
                    .authorName((String) row[3])
                    .borrowCount((Long) row[4])
                    .build());
        }
        return books;
    }
}
