package com.library.management.repository;

import com.library.management.entity.BookIssue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookIssueRepository extends JpaRepository<BookIssue, Long> {

    List<BookIssue> findByStudentIdAndStatus(Long studentId, BookIssue.IssueStatus status);

    long countByStudentIdAndStatus(Long studentId, BookIssue.IssueStatus status);

    long countByBookIdAndStatus(Long bookId, BookIssue.IssueStatus status);

    @Query("SELECT bi FROM BookIssue bi WHERE bi.status = :status AND bi.dueDate < :now")
    List<BookIssue> findOverdueIssues(@Param("status") BookIssue.IssueStatus status, @Param("now") LocalDateTime now);

    @Query("SELECT COUNT(bi) FROM BookIssue bi WHERE bi.status = :status AND bi.dueDate < :now")
    long countOverdueIssues(@Param("status") BookIssue.IssueStatus status, @Param("now") LocalDateTime now);

    Page<BookIssue> findByStudentId(Long studentId, Pageable pageable);

    Optional<BookIssue> findByIdAndStatus(Long id, BookIssue.IssueStatus status);

    @Query("SELECT bi FROM BookIssue bi WHERE " +
            "(:search IS NULL OR LOWER(bi.book.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(bi.student.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(bi.student.lastName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<BookIssue> searchIssues(@Param("search") String search, Pageable pageable);

    long countByStatus(BookIssue.IssueStatus status);

    long countByStatusAndFinePaid(BookIssue.IssueStatus status, boolean finePaid);

    @Query(value = "SELECT CAST(EXTRACT(MONTH FROM bi.issue_date) AS integer) as month, CAST(EXTRACT(YEAR FROM bi.issue_date) AS integer) as year, CAST(COUNT(bi) AS bigint) as count " +
            "FROM book_issues bi WHERE bi.issue_date >= ?1 GROUP BY EXTRACT(YEAR FROM bi.issue_date), EXTRACT(MONTH FROM bi.issue_date) ORDER BY year, month", nativeQuery = true)
    List<Object[]> getMonthlyIssueStats(LocalDateTime since);

    @Query("SELECT bi.book.id, bi.book.title, bi.book.isbn, bi.book.author.name, COUNT(bi) as cnt " +
            "FROM BookIssue bi GROUP BY bi.book.id, bi.book.title, bi.book.isbn, bi.book.author.name ORDER BY cnt DESC")
    List<Object[]> findTopBorrowedBooks(Pageable pageable);
}
