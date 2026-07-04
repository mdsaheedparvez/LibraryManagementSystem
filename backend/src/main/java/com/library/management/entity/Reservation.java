package com.library.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "reservation_date", nullable = false)
    private LocalDateTime reservationDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    @Column(name = "notification_sent")
    private Boolean notificationSent = false;

    @Column(name = "queue_position")
    private Integer queuePosition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Reservation() {
    }

    public Reservation(Long id, Book book, User user, LocalDateTime reservationDate, LocalDateTime expiryDate,
                       Boolean notificationSent, Integer queuePosition, ReservationStatus status,
                       String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.book = book;
        this.user = user;
        this.reservationDate = reservationDate;
        this.expiryDate = expiryDate;
        this.notificationSent = notificationSent;
        this.queuePosition = queuePosition;
        this.status = status;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LocalDateTime getReservationDate() { return reservationDate; }
    public void setReservationDate(LocalDateTime reservationDate) { this.reservationDate = reservationDate; }
    public LocalDateTime getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }
    public Boolean getNotificationSent() { return notificationSent; }
    public void setNotificationSent(Boolean notificationSent) { this.notificationSent = notificationSent; }
    public Integer getQueuePosition() { return queuePosition; }
    public void setQueuePosition(Integer queuePosition) { this.queuePosition = queuePosition; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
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
        Reservation that = (Reservation) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Reservation(" +
                "id=" + id +
                ", status=" + status +
                ")";
    }

    public static ReservationBuilder builder() {
        return new ReservationBuilder();
    }

    public static class ReservationBuilder {
        private Long id;
        private Book book;
        private User user;
        private LocalDateTime reservationDate;
        private LocalDateTime expiryDate;
        private Boolean notificationSent = false;
        private Integer queuePosition;
        private ReservationStatus status;
        private String notes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        ReservationBuilder() {}

        public ReservationBuilder id(Long id) { this.id = id; return this; }
        public ReservationBuilder book(Book book) { this.book = book; return this; }
        public ReservationBuilder user(User user) { this.user = user; return this; }
        public ReservationBuilder reservationDate(LocalDateTime reservationDate) { this.reservationDate = reservationDate; return this; }
        public ReservationBuilder expiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; return this; }
        public ReservationBuilder notificationSent(Boolean notificationSent) { this.notificationSent = notificationSent; return this; }
        public ReservationBuilder queuePosition(Integer queuePosition) { this.queuePosition = queuePosition; return this; }
        public ReservationBuilder status(ReservationStatus status) { this.status = status; return this; }
        public ReservationBuilder notes(String notes) { this.notes = notes; return this; }
        public ReservationBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public ReservationBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Reservation build() {
            return new Reservation(id, book, user, reservationDate, expiryDate, notificationSent,
                    queuePosition, status, notes, createdAt, updatedAt);
        }
    }

    public enum ReservationStatus {
        ACTIVE,
        FULFILLED,
        CANCELLED,
        EXPIRED
    }
}
