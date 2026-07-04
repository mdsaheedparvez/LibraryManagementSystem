package com.library.management.dto.request;

import jakarta.validation.constraints.NotNull;

public class ReservationRequest {

    @NotNull(message = "Book ID is required")
    private Long bookId;

    @NotNull(message = "User ID is required")
    private Long userId;

    private String notes;

    public ReservationRequest() {
    }

    public ReservationRequest(Long bookId, Long userId, String notes) {
        this.bookId = bookId;
        this.userId = userId;
        this.notes = notes;
    }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static ReservationRequestBuilder builder() {
        return new ReservationRequestBuilder();
    }

    public static class ReservationRequestBuilder {
        private Long bookId;
        private Long userId;
        private String notes;

        ReservationRequestBuilder() {}

        public ReservationRequestBuilder bookId(Long bookId) { this.bookId = bookId; return this; }
        public ReservationRequestBuilder userId(Long userId) { this.userId = userId; return this; }
        public ReservationRequestBuilder notes(String notes) { this.notes = notes; return this; }

        public ReservationRequest build() {
            return new ReservationRequest(bookId, userId, notes);
        }
    }
}
