package com.library.management.dto.response;

import com.library.management.entity.BookIssue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookIssueResponse {

    private Long id;
    private Long bookId;
    private String bookTitle;
    private String bookIsbn;
    private String issuedByName;
    private Long issuedById;
    private String studentName;
    private Long studentId;
    private String studentEmail;
    private LocalDateTime issueDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private Integer renewCount;
    private BookIssue.IssueStatus status;
    private BigDecimal fineAmount;
    private boolean finePaid;
    private String notes;
    private boolean isOverdue;
    private long overdueDays;
    private LocalDateTime createdAt;

    public BookIssueResponse() {
    }

    public BookIssueResponse(Long id, Long bookId, String bookTitle, String bookIsbn, String issuedByName,
                             Long issuedById, String studentName, Long studentId, String studentEmail,
                             LocalDateTime issueDate, LocalDateTime dueDate, LocalDateTime returnDate,
                             Integer renewCount, BookIssue.IssueStatus status, BigDecimal fineAmount,
                             boolean finePaid, String notes, boolean isOverdue, long overdueDays,
                             LocalDateTime createdAt) {
        this.id = id;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.bookIsbn = bookIsbn;
        this.issuedByName = issuedByName;
        this.issuedById = issuedById;
        this.studentName = studentName;
        this.studentId = studentId;
        this.studentEmail = studentEmail;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.renewCount = renewCount;
        this.status = status;
        this.fineAmount = fineAmount;
        this.finePaid = finePaid;
        this.notes = notes;
        this.isOverdue = isOverdue;
        this.overdueDays = overdueDays;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public String getBookIsbn() { return bookIsbn; }
    public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }
    public String getIssuedByName() { return issuedByName; }
    public void setIssuedByName(String issuedByName) { this.issuedByName = issuedByName; }
    public Long getIssuedById() { return issuedById; }
    public void setIssuedById(Long issuedById) { this.issuedById = issuedById; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public LocalDateTime getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDateTime issueDate) { this.issueDate = issueDate; }
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public LocalDateTime getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }
    public Integer getRenewCount() { return renewCount; }
    public void setRenewCount(Integer renewCount) { this.renewCount = renewCount; }
    public BookIssue.IssueStatus getStatus() { return status; }
    public void setStatus(BookIssue.IssueStatus status) { this.status = status; }
    public BigDecimal getFineAmount() { return fineAmount; }
    public void setFineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; }
    public boolean isFinePaid() { return finePaid; }
    public void setFinePaid(boolean finePaid) { this.finePaid = finePaid; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public boolean isOverdue() { return isOverdue; }
    public void setOverdue(boolean overdue) { isOverdue = overdue; }
    public long getOverdueDays() { return overdueDays; }
    public void setOverdueDays(long overdueDays) { this.overdueDays = overdueDays; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static BookIssueResponseBuilder builder() {
        return new BookIssueResponseBuilder();
    }

    public static class BookIssueResponseBuilder {
        private Long id;
        private Long bookId;
        private String bookTitle;
        private String bookIsbn;
        private String issuedByName;
        private Long issuedById;
        private String studentName;
        private Long studentId;
        private String studentEmail;
        private LocalDateTime issueDate;
        private LocalDateTime dueDate;
        private LocalDateTime returnDate;
        private Integer renewCount;
        private BookIssue.IssueStatus status;
        private BigDecimal fineAmount;
        private boolean finePaid;
        private String notes;
        private boolean isOverdue;
        private long overdueDays;
        private LocalDateTime createdAt;

        BookIssueResponseBuilder() {}

        public BookIssueResponseBuilder id(Long id) { this.id = id; return this; }
        public BookIssueResponseBuilder bookId(Long bookId) { this.bookId = bookId; return this; }
        public BookIssueResponseBuilder bookTitle(String bookTitle) { this.bookTitle = bookTitle; return this; }
        public BookIssueResponseBuilder bookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; return this; }
        public BookIssueResponseBuilder issuedByName(String issuedByName) { this.issuedByName = issuedByName; return this; }
        public BookIssueResponseBuilder issuedById(Long issuedById) { this.issuedById = issuedById; return this; }
        public BookIssueResponseBuilder studentName(String studentName) { this.studentName = studentName; return this; }
        public BookIssueResponseBuilder studentId(Long studentId) { this.studentId = studentId; return this; }
        public BookIssueResponseBuilder studentEmail(String studentEmail) { this.studentEmail = studentEmail; return this; }
        public BookIssueResponseBuilder issueDate(LocalDateTime issueDate) { this.issueDate = issueDate; return this; }
        public BookIssueResponseBuilder dueDate(LocalDateTime dueDate) { this.dueDate = dueDate; return this; }
        public BookIssueResponseBuilder returnDate(LocalDateTime returnDate) { this.returnDate = returnDate; return this; }
        public BookIssueResponseBuilder renewCount(Integer renewCount) { this.renewCount = renewCount; return this; }
        public BookIssueResponseBuilder status(BookIssue.IssueStatus status) { this.status = status; return this; }
        public BookIssueResponseBuilder fineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; return this; }
        public BookIssueResponseBuilder finePaid(boolean finePaid) { this.finePaid = finePaid; return this; }
        public BookIssueResponseBuilder notes(String notes) { this.notes = notes; return this; }
        public BookIssueResponseBuilder isOverdue(boolean isOverdue) { this.isOverdue = isOverdue; return this; }
        public BookIssueResponseBuilder overdueDays(long overdueDays) { this.overdueDays = overdueDays; return this; }
        public BookIssueResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public BookIssueResponse build() {
            return new BookIssueResponse(id, bookId, bookTitle, bookIsbn, issuedByName, issuedById,
                    studentName, studentId, studentEmail, issueDate, dueDate, returnDate, renewCount,
                    status, fineAmount, finePaid, notes, isOverdue, overdueDays, createdAt);
        }
    }
}
