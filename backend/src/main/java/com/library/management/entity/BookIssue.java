package com.library.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "book_issues")
public class BookIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User issuedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "issue_date", nullable = false)
    private LocalDateTime issueDate;

    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;

    @Column(name = "return_date")
    private LocalDateTime returnDate;

    @Column(name = "renew_count")
    private Integer renewCount = 0;

    @Column(name = "last_renewed_date")
    private LocalDateTime lastRenewedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IssueStatus status;

    @Column(precision = 10, scale = 2)
    private BigDecimal fineAmount;

    @Column(name = "fine_paid")
    private Boolean finePaid = false;

    @Column(name = "fine_paid_date")
    private LocalDateTime finePaidDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public BookIssue() {
    }

    public BookIssue(Long id, Book book, User issuedBy, User student, LocalDateTime issueDate,
                     LocalDateTime dueDate, LocalDateTime returnDate, Integer renewCount,
                     LocalDateTime lastRenewedDate, IssueStatus status, BigDecimal fineAmount,
                     Boolean finePaid, LocalDateTime finePaidDate, String notes, Long version,
                     LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.book = book;
        this.issuedBy = issuedBy;
        this.student = student;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.renewCount = renewCount;
        this.lastRenewedDate = lastRenewedDate;
        this.status = status;
        this.fineAmount = fineAmount;
        this.finePaid = finePaid;
        this.finePaidDate = finePaidDate;
        this.notes = notes;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public User getIssuedBy() { return issuedBy; }
    public void setIssuedBy(User issuedBy) { this.issuedBy = issuedBy; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public LocalDateTime getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDateTime issueDate) { this.issueDate = issueDate; }
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public LocalDateTime getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }
    public Integer getRenewCount() { return renewCount; }
    public void setRenewCount(Integer renewCount) { this.renewCount = renewCount; }
    public LocalDateTime getLastRenewedDate() { return lastRenewedDate; }
    public void setLastRenewedDate(LocalDateTime lastRenewedDate) { this.lastRenewedDate = lastRenewedDate; }
    public IssueStatus getStatus() { return status; }
    public void setStatus(IssueStatus status) { this.status = status; }
    public BigDecimal getFineAmount() { return fineAmount; }
    public void setFineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; }
    public Boolean getFinePaid() { return finePaid; }
    public void setFinePaid(Boolean finePaid) { this.finePaid = finePaid; }
    public LocalDateTime getFinePaidDate() { return finePaidDate; }
    public void setFinePaidDate(LocalDateTime finePaidDate) { this.finePaidDate = finePaidDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BookIssue bookIssue = (BookIssue) o;
        return Objects.equals(id, bookIssue.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "BookIssue(" +
                "id=" + id +
                ", status=" + status +
                ")";
    }

    public static BookIssueBuilder builder() {
        return new BookIssueBuilder();
    }

    public static class BookIssueBuilder {
        private Long id;
        private Book book;
        private User issuedBy;
        private User student;
        private LocalDateTime issueDate;
        private LocalDateTime dueDate;
        private LocalDateTime returnDate;
        private Integer renewCount = 0;
        private LocalDateTime lastRenewedDate;
        private IssueStatus status;
        private BigDecimal fineAmount;
        private Boolean finePaid = false;
        private LocalDateTime finePaidDate;
        private String notes;
        private Long version;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        BookIssueBuilder() {}

        public BookIssueBuilder id(Long id) { this.id = id; return this; }
        public BookIssueBuilder book(Book book) { this.book = book; return this; }
        public BookIssueBuilder issuedBy(User issuedBy) { this.issuedBy = issuedBy; return this; }
        public BookIssueBuilder student(User student) { this.student = student; return this; }
        public BookIssueBuilder issueDate(LocalDateTime issueDate) { this.issueDate = issueDate; return this; }
        public BookIssueBuilder dueDate(LocalDateTime dueDate) { this.dueDate = dueDate; return this; }
        public BookIssueBuilder returnDate(LocalDateTime returnDate) { this.returnDate = returnDate; return this; }
        public BookIssueBuilder renewCount(Integer renewCount) { this.renewCount = renewCount; return this; }
        public BookIssueBuilder lastRenewedDate(LocalDateTime lastRenewedDate) { this.lastRenewedDate = lastRenewedDate; return this; }
        public BookIssueBuilder status(IssueStatus status) { this.status = status; return this; }
        public BookIssueBuilder fineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; return this; }
        public BookIssueBuilder finePaid(Boolean finePaid) { this.finePaid = finePaid; return this; }
        public BookIssueBuilder finePaidDate(LocalDateTime finePaidDate) { this.finePaidDate = finePaidDate; return this; }
        public BookIssueBuilder notes(String notes) { this.notes = notes; return this; }
        public BookIssueBuilder version(Long version) { this.version = version; return this; }
        public BookIssueBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public BookIssueBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public BookIssue build() {
            return new BookIssue(id, book, issuedBy, student, issueDate, dueDate, returnDate, renewCount,
                    lastRenewedDate, status, fineAmount, finePaid, finePaidDate, notes, version,
                    createdAt, updatedAt);
        }
    }

    public enum IssueStatus {
        ISSUED,
        RENEWED,
        RETURNED,
        OVERDUE,
        LOST
    }
}
