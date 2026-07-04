package com.library.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "fines")
public class Fine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_issue_id", nullable = false)
    private BookIssue bookIssue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "days_overdue")
    private Integer daysOverdue;

    @Column(name = "fine_date", nullable = false)
    private LocalDateTime fineDate;

    @Column(name = "paid_date")
    private LocalDateTime paidDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FineStatus status;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Fine() {
    }

    public Fine(Long id, BookIssue bookIssue, User user, BigDecimal amount, Integer daysOverdue,
                LocalDateTime fineDate, LocalDateTime paidDate, FineStatus status, String description,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.bookIssue = bookIssue;
        this.user = user;
        this.amount = amount;
        this.daysOverdue = daysOverdue;
        this.fineDate = fineDate;
        this.paidDate = paidDate;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BookIssue getBookIssue() { return bookIssue; }
    public void setBookIssue(BookIssue bookIssue) { this.bookIssue = bookIssue; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Integer getDaysOverdue() { return daysOverdue; }
    public void setDaysOverdue(Integer daysOverdue) { this.daysOverdue = daysOverdue; }
    public LocalDateTime getFineDate() { return fineDate; }
    public void setFineDate(LocalDateTime fineDate) { this.fineDate = fineDate; }
    public LocalDateTime getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDateTime paidDate) { this.paidDate = paidDate; }
    public FineStatus getStatus() { return status; }
    public void setStatus(FineStatus status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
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
        Fine fine = (Fine) o;
        return Objects.equals(id, fine.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Fine(" +
                "id=" + id +
                ", amount=" + amount +
                ", status=" + status +
                ")";
    }

    public static FineBuilder builder() {
        return new FineBuilder();
    }

    public static class FineBuilder {
        private Long id;
        private BookIssue bookIssue;
        private User user;
        private BigDecimal amount;
        private Integer daysOverdue;
        private LocalDateTime fineDate;
        private LocalDateTime paidDate;
        private FineStatus status;
        private String description;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        FineBuilder() {}

        public FineBuilder id(Long id) { this.id = id; return this; }
        public FineBuilder bookIssue(BookIssue bookIssue) { this.bookIssue = bookIssue; return this; }
        public FineBuilder user(User user) { this.user = user; return this; }
        public FineBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public FineBuilder daysOverdue(Integer daysOverdue) { this.daysOverdue = daysOverdue; return this; }
        public FineBuilder fineDate(LocalDateTime fineDate) { this.fineDate = fineDate; return this; }
        public FineBuilder paidDate(LocalDateTime paidDate) { this.paidDate = paidDate; return this; }
        public FineBuilder status(FineStatus status) { this.status = status; return this; }
        public FineBuilder description(String description) { this.description = description; return this; }
        public FineBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public FineBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Fine build() {
            return new Fine(id, bookIssue, user, amount, daysOverdue, fineDate, paidDate, status,
                    description, createdAt, updatedAt);
        }
    }

    public enum FineStatus {
        PENDING,
        PAID,
        WAIVED
    }
}
