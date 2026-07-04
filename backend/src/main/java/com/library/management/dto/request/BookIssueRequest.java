package com.library.management.dto.request;

import jakarta.validation.constraints.NotNull;

public class BookIssueRequest {

    @NotNull(message = "Book ID is required")
    private Long bookId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private Integer renewDays;

    private String notes;

    public BookIssueRequest() {
    }

    public BookIssueRequest(Long bookId, Long studentId, Integer renewDays, String notes) {
        this.bookId = bookId;
        this.studentId = studentId;
        this.renewDays = renewDays;
        this.notes = notes;
    }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Integer getRenewDays() { return renewDays; }
    public void setRenewDays(Integer renewDays) { this.renewDays = renewDays; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static BookIssueRequestBuilder builder() {
        return new BookIssueRequestBuilder();
    }

    public static class BookIssueRequestBuilder {
        private Long bookId;
        private Long studentId;
        private Integer renewDays;
        private String notes;

        BookIssueRequestBuilder() {}

        public BookIssueRequestBuilder bookId(Long bookId) { this.bookId = bookId; return this; }
        public BookIssueRequestBuilder studentId(Long studentId) { this.studentId = studentId; return this; }
        public BookIssueRequestBuilder renewDays(Integer renewDays) { this.renewDays = renewDays; return this; }
        public BookIssueRequestBuilder notes(String notes) { this.notes = notes; return this; }

        public BookIssueRequest build() {
            return new BookIssueRequest(bookId, studentId, renewDays, notes);
        }
    }
}
