package com.library.management.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class DashboardResponse {

    private long totalBooks;
    private long availableBooks;
    private long issuedBooks;
    private long reservedBooks;
    private long overdueBooks;
    private long totalStudents;
    private long totalLibrarians;
    private BigDecimal fineCollected;

    private List<MonthlyIssueData> monthlyIssues;
    private List<CategoryDistribution> categoryDistribution;
    private List<TopBorrowedBook> topBorrowedBooks;

    public DashboardResponse() {
    }

    public DashboardResponse(long totalBooks, long availableBooks, long issuedBooks, long reservedBooks,
                             long overdueBooks, long totalStudents, long totalLibrarians,
                             BigDecimal fineCollected, List<MonthlyIssueData> monthlyIssues,
                             List<CategoryDistribution> categoryDistribution,
                             List<TopBorrowedBook> topBorrowedBooks) {
        this.totalBooks = totalBooks;
        this.availableBooks = availableBooks;
        this.issuedBooks = issuedBooks;
        this.reservedBooks = reservedBooks;
        this.overdueBooks = overdueBooks;
        this.totalStudents = totalStudents;
        this.totalLibrarians = totalLibrarians;
        this.fineCollected = fineCollected;
        this.monthlyIssues = monthlyIssues;
        this.categoryDistribution = categoryDistribution;
        this.topBorrowedBooks = topBorrowedBooks;
    }

    public long getTotalBooks() { return totalBooks; }
    public void setTotalBooks(long totalBooks) { this.totalBooks = totalBooks; }
    public long getAvailableBooks() { return availableBooks; }
    public void setAvailableBooks(long availableBooks) { this.availableBooks = availableBooks; }
    public long getIssuedBooks() { return issuedBooks; }
    public void setIssuedBooks(long issuedBooks) { this.issuedBooks = issuedBooks; }
    public long getReservedBooks() { return reservedBooks; }
    public void setReservedBooks(long reservedBooks) { this.reservedBooks = reservedBooks; }
    public long getOverdueBooks() { return overdueBooks; }
    public void setOverdueBooks(long overdueBooks) { this.overdueBooks = overdueBooks; }
    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
    public long getTotalLibrarians() { return totalLibrarians; }
    public void setTotalLibrarians(long totalLibrarians) { this.totalLibrarians = totalLibrarians; }
    public BigDecimal getFineCollected() { return fineCollected; }
    public void setFineCollected(BigDecimal fineCollected) { this.fineCollected = fineCollected; }
    public List<MonthlyIssueData> getMonthlyIssues() { return monthlyIssues; }
    public void setMonthlyIssues(List<MonthlyIssueData> monthlyIssues) { this.monthlyIssues = monthlyIssues; }
    public List<CategoryDistribution> getCategoryDistribution() { return categoryDistribution; }
    public void setCategoryDistribution(List<CategoryDistribution> categoryDistribution) { this.categoryDistribution = categoryDistribution; }
    public List<TopBorrowedBook> getTopBorrowedBooks() { return topBorrowedBooks; }
    public void setTopBorrowedBooks(List<TopBorrowedBook> topBorrowedBooks) { this.topBorrowedBooks = topBorrowedBooks; }

    public static DashboardResponseBuilder builder() {
        return new DashboardResponseBuilder();
    }

    public static class DashboardResponseBuilder {
        private long totalBooks;
        private long availableBooks;
        private long issuedBooks;
        private long reservedBooks;
        private long overdueBooks;
        private long totalStudents;
        private long totalLibrarians;
        private BigDecimal fineCollected;
        private List<MonthlyIssueData> monthlyIssues;
        private List<CategoryDistribution> categoryDistribution;
        private List<TopBorrowedBook> topBorrowedBooks;

        DashboardResponseBuilder() {}

        public DashboardResponseBuilder totalBooks(long totalBooks) { this.totalBooks = totalBooks; return this; }
        public DashboardResponseBuilder availableBooks(long availableBooks) { this.availableBooks = availableBooks; return this; }
        public DashboardResponseBuilder issuedBooks(long issuedBooks) { this.issuedBooks = issuedBooks; return this; }
        public DashboardResponseBuilder reservedBooks(long reservedBooks) { this.reservedBooks = reservedBooks; return this; }
        public DashboardResponseBuilder overdueBooks(long overdueBooks) { this.overdueBooks = overdueBooks; return this; }
        public DashboardResponseBuilder totalStudents(long totalStudents) { this.totalStudents = totalStudents; return this; }
        public DashboardResponseBuilder totalLibrarians(long totalLibrarians) { this.totalLibrarians = totalLibrarians; return this; }
        public DashboardResponseBuilder fineCollected(BigDecimal fineCollected) { this.fineCollected = fineCollected; return this; }
        public DashboardResponseBuilder monthlyIssues(List<MonthlyIssueData> monthlyIssues) { this.monthlyIssues = monthlyIssues; return this; }
        public DashboardResponseBuilder categoryDistribution(List<CategoryDistribution> categoryDistribution) { this.categoryDistribution = categoryDistribution; return this; }
        public DashboardResponseBuilder topBorrowedBooks(List<TopBorrowedBook> topBorrowedBooks) { this.topBorrowedBooks = topBorrowedBooks; return this; }

        public DashboardResponse build() {
            return new DashboardResponse(totalBooks, availableBooks, issuedBooks, reservedBooks,
                    overdueBooks, totalStudents, totalLibrarians, fineCollected, monthlyIssues,
                    categoryDistribution, topBorrowedBooks);
        }
    }

    public static class MonthlyIssueData {
        private int year;
        private int month;
        private long count;

        public MonthlyIssueData() {
        }

        public MonthlyIssueData(int year, int month, long count) {
            this.year = year;
            this.month = month;
            this.count = count;
        }

        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }
        public int getMonth() { return month; }
        public void setMonth(int month) { this.month = month; }
        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            MonthlyIssueData that = (MonthlyIssueData) o;
            return year == that.year && month == that.month && count == that.count;
        }

        @Override
        public int hashCode() {
            return Objects.hash(year, month, count);
        }

        @Override
        public String toString() {
            return "MonthlyIssueData(year=" + year + ", month=" + month + ", count=" + count + ")";
        }

        public static MonthlyIssueDataBuilder builder() {
            return new MonthlyIssueDataBuilder();
        }

        public static class MonthlyIssueDataBuilder {
            private int year;
            private int month;
            private long count;

            MonthlyIssueDataBuilder() {}

            public MonthlyIssueDataBuilder year(int year) { this.year = year; return this; }
            public MonthlyIssueDataBuilder month(int month) { this.month = month; return this; }
            public MonthlyIssueDataBuilder count(long count) { this.count = count; return this; }

            public MonthlyIssueData build() {
                return new MonthlyIssueData(year, month, count);
            }
        }
    }

    public static class CategoryDistribution {
        private String categoryName;
        private long count;
        private double percentage;

        public CategoryDistribution() {
        }

        public CategoryDistribution(String categoryName, long count, double percentage) {
            this.categoryName = categoryName;
            this.count = count;
            this.percentage = percentage;
        }

        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }
        public double getPercentage() { return percentage; }
        public void setPercentage(double percentage) { this.percentage = percentage; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CategoryDistribution that = (CategoryDistribution) o;
            return count == that.count && Double.compare(percentage, that.percentage) == 0;
        }

        @Override
        public int hashCode() {
            return Objects.hash(categoryName, count, percentage);
        }

        @Override
        public String toString() {
            return "CategoryDistribution(categoryName=" + categoryName + ", count=" + count + ", percentage=" + percentage + ")";
        }

        public static CategoryDistributionBuilder builder() {
            return new CategoryDistributionBuilder();
        }

        public static class CategoryDistributionBuilder {
            private String categoryName;
            private long count;
            private double percentage;

            CategoryDistributionBuilder() {}

            public CategoryDistributionBuilder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
            public CategoryDistributionBuilder count(long count) { this.count = count; return this; }
            public CategoryDistributionBuilder percentage(double percentage) { this.percentage = percentage; return this; }

            public CategoryDistribution build() {
                return new CategoryDistribution(categoryName, count, percentage);
            }
        }
    }

    public static class TopBorrowedBook {
        private Long bookId;
        private String bookTitle;
        private String isbn;
        private String authorName;
        private long borrowCount;

        public TopBorrowedBook() {
        }

        public TopBorrowedBook(Long bookId, String bookTitle, String isbn, String authorName, long borrowCount) {
            this.bookId = bookId;
            this.bookTitle = bookTitle;
            this.isbn = isbn;
            this.authorName = authorName;
            this.borrowCount = borrowCount;
        }

        public Long getBookId() { return bookId; }
        public void setBookId(Long bookId) { this.bookId = bookId; }
        public String getBookTitle() { return bookTitle; }
        public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
        public String getIsbn() { return isbn; }
        public void setIsbn(String isbn) { this.isbn = isbn; }
        public String getAuthorName() { return authorName; }
        public void setAuthorName(String authorName) { this.authorName = authorName; }
        public long getBorrowCount() { return borrowCount; }
        public void setBorrowCount(long borrowCount) { this.borrowCount = borrowCount; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TopBorrowedBook that = (TopBorrowedBook) o;
            return borrowCount == that.borrowCount;
        }

        @Override
        public int hashCode() {
            return Objects.hash(bookId, borrowCount);
        }

        @Override
        public String toString() {
            return "TopBorrowedBook(bookId=" + bookId + ", bookTitle=" + bookTitle + ", borrowCount=" + borrowCount + ")";
        }

        public static TopBorrowedBookBuilder builder() {
            return new TopBorrowedBookBuilder();
        }

        public static class TopBorrowedBookBuilder {
            private Long bookId;
            private String bookTitle;
            private String isbn;
            private String authorName;
            private long borrowCount;

            TopBorrowedBookBuilder() {}

            public TopBorrowedBookBuilder bookId(Long bookId) { this.bookId = bookId; return this; }
            public TopBorrowedBookBuilder bookTitle(String bookTitle) { this.bookTitle = bookTitle; return this; }
            public TopBorrowedBookBuilder isbn(String isbn) { this.isbn = isbn; return this; }
            public TopBorrowedBookBuilder authorName(String authorName) { this.authorName = authorName; return this; }
            public TopBorrowedBookBuilder borrowCount(long borrowCount) { this.borrowCount = borrowCount; return this; }

            public TopBorrowedBook build() {
                return new TopBorrowedBook(bookId, bookTitle, isbn, authorName, borrowCount);
            }
        }
    }
}
