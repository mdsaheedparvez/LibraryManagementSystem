package com.library.management.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookResponse {

    private Long id;
    private String isbn;
    private String title;
    private String authorName;
    private Long authorId;
    private String publisherName;
    private Long publisherId;
    private String categoryName;
    private Long categoryId;
    private String language;
    private String edition;
    private BigDecimal price;
    private String shelfNumber;
    private Integer quantity;
    private Integer availableCopies;
    private Integer reservedCopies;
    private String description;
    private String coverImage;
    private Integer publicationYear;
    private Integer pageCount;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BookResponse() {
    }

    public BookResponse(Long id, String isbn, String title, String authorName, Long authorId,
                        String publisherName, Long publisherId, String categoryName, Long categoryId,
                        String language, String edition, BigDecimal price, String shelfNumber,
                        Integer quantity, Integer availableCopies, Integer reservedCopies,
                        String description, String coverImage, Integer publicationYear,
                        Integer pageCount, boolean active, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.authorName = authorName;
        this.authorId = authorId;
        this.publisherName = publisherName;
        this.publisherId = publisherId;
        this.categoryName = categoryName;
        this.categoryId = categoryId;
        this.language = language;
        this.edition = edition;
        this.price = price;
        this.shelfNumber = shelfNumber;
        this.quantity = quantity;
        this.availableCopies = availableCopies;
        this.reservedCopies = reservedCopies;
        this.description = description;
        this.coverImage = coverImage;
        this.publicationYear = publicationYear;
        this.pageCount = pageCount;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }
    public Long getPublisherId() { return publisherId; }
    public void setPublisherId(Long publisherId) { this.publisherId = publisherId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getEdition() { return edition; }
    public void setEdition(String edition) { this.edition = edition; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getShelfNumber() { return shelfNumber; }
    public void setShelfNumber(String shelfNumber) { this.shelfNumber = shelfNumber; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Integer getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(Integer availableCopies) { this.availableCopies = availableCopies; }
    public Integer getReservedCopies() { return reservedCopies; }
    public void setReservedCopies(Integer reservedCopies) { this.reservedCopies = reservedCopies; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
    public Integer getPublicationYear() { return publicationYear; }
    public void setPublicationYear(Integer publicationYear) { this.publicationYear = publicationYear; }
    public Integer getPageCount() { return pageCount; }
    public void setPageCount(Integer pageCount) { this.pageCount = pageCount; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static BookResponseBuilder builder() {
        return new BookResponseBuilder();
    }

    public static class BookResponseBuilder {
        private Long id;
        private String isbn;
        private String title;
        private String authorName;
        private Long authorId;
        private String publisherName;
        private Long publisherId;
        private String categoryName;
        private Long categoryId;
        private String language;
        private String edition;
        private BigDecimal price;
        private String shelfNumber;
        private Integer quantity;
        private Integer availableCopies;
        private Integer reservedCopies;
        private String description;
        private String coverImage;
        private Integer publicationYear;
        private Integer pageCount;
        private boolean active;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        BookResponseBuilder() {}

        public BookResponseBuilder id(Long id) { this.id = id; return this; }
        public BookResponseBuilder isbn(String isbn) { this.isbn = isbn; return this; }
        public BookResponseBuilder title(String title) { this.title = title; return this; }
        public BookResponseBuilder authorName(String authorName) { this.authorName = authorName; return this; }
        public BookResponseBuilder authorId(Long authorId) { this.authorId = authorId; return this; }
        public BookResponseBuilder publisherName(String publisherName) { this.publisherName = publisherName; return this; }
        public BookResponseBuilder publisherId(Long publisherId) { this.publisherId = publisherId; return this; }
        public BookResponseBuilder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public BookResponseBuilder categoryId(Long categoryId) { this.categoryId = categoryId; return this; }
        public BookResponseBuilder language(String language) { this.language = language; return this; }
        public BookResponseBuilder edition(String edition) { this.edition = edition; return this; }
        public BookResponseBuilder price(BigDecimal price) { this.price = price; return this; }
        public BookResponseBuilder shelfNumber(String shelfNumber) { this.shelfNumber = shelfNumber; return this; }
        public BookResponseBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public BookResponseBuilder availableCopies(Integer availableCopies) { this.availableCopies = availableCopies; return this; }
        public BookResponseBuilder reservedCopies(Integer reservedCopies) { this.reservedCopies = reservedCopies; return this; }
        public BookResponseBuilder description(String description) { this.description = description; return this; }
        public BookResponseBuilder coverImage(String coverImage) { this.coverImage = coverImage; return this; }
        public BookResponseBuilder publicationYear(Integer publicationYear) { this.publicationYear = publicationYear; return this; }
        public BookResponseBuilder pageCount(Integer pageCount) { this.pageCount = pageCount; return this; }
        public BookResponseBuilder active(boolean active) { this.active = active; return this; }
        public BookResponseBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public BookResponseBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public BookResponse build() {
            return new BookResponse(id, isbn, title, authorName, authorId, publisherName, publisherId,
                    categoryName, categoryId, language, edition, price, shelfNumber, quantity,
                    availableCopies, reservedCopies, description, coverImage, publicationYear,
                    pageCount, active, createdAt, updatedAt);
        }
    }
}
