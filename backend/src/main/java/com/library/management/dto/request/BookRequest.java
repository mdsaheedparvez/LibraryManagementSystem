package com.library.management.dto.request;

import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

public class BookRequest {

    @NotBlank(message = "ISBN is required")
    @Pattern(regexp = "^(?:ISBN(?:-1[03])?:? )?(?=[0-9X]{10}$|(?=(?:[0-9]+[- ]){3})[- 0-9X]{13}$|97[89][0-9]{10}$|(?=(?:[0-9]+[- ]){4})[- 0-9]{17}$)(?:97[89][- ]?)?[0-9]{1,5}[- ]?[0-9]+[- ]?[0-9]+[- ]?[0-9X]$",
            message = "Invalid ISBN format")
    private String isbn;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    @NotNull(message = "Author ID is required")
    private Long authorId;

    @NotNull(message = "Publisher ID is required")
    private Long publisherId;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotBlank(message = "Language is required")
    @Size(max = 50, message = "Language must not exceed 50 characters")
    private String language;

    @Size(max = 50, message = "Edition must not exceed 50 characters")
    private String edition;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @DecimalMax(value = "999999.99", message = "Price must not exceed 999999.99")
    private BigDecimal price;

    @Size(max = 20, message = "Shelf number must not exceed 20 characters")
    private String shelfNumber;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 9999, message = "Quantity must not exceed 9999")
    private Integer quantity;

    private Integer publicationYear;

    private Integer pageCount;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private MultipartFile coverImage;

    public BookRequest() {
    }

    public BookRequest(String isbn, String title, Long authorId, Long publisherId, Long categoryId,
                       String language, String edition, BigDecimal price, String shelfNumber,
                       Integer quantity, Integer publicationYear, Integer pageCount,
                       String description, MultipartFile coverImage) {
        this.isbn = isbn;
        this.title = title;
        this.authorId = authorId;
        this.publisherId = publisherId;
        this.categoryId = categoryId;
        this.language = language;
        this.edition = edition;
        this.price = price;
        this.shelfNumber = shelfNumber;
        this.quantity = quantity;
        this.publicationYear = publicationYear;
        this.pageCount = pageCount;
        this.description = description;
        this.coverImage = coverImage;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public Long getPublisherId() { return publisherId; }
    public void setPublisherId(Long publisherId) { this.publisherId = publisherId; }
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
    public Integer getPublicationYear() { return publicationYear; }
    public void setPublicationYear(Integer publicationYear) { this.publicationYear = publicationYear; }
    public Integer getPageCount() { return pageCount; }
    public void setPageCount(Integer pageCount) { this.pageCount = pageCount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public MultipartFile getCoverImage() { return coverImage; }
    public void setCoverImage(MultipartFile coverImage) { this.coverImage = coverImage; }

    public static BookRequestBuilder builder() {
        return new BookRequestBuilder();
    }

    public static class BookRequestBuilder {
        private String isbn;
        private String title;
        private Long authorId;
        private Long publisherId;
        private Long categoryId;
        private String language;
        private String edition;
        private BigDecimal price;
        private String shelfNumber;
        private Integer quantity;
        private Integer publicationYear;
        private Integer pageCount;
        private String description;
        private MultipartFile coverImage;

        BookRequestBuilder() {}

        public BookRequestBuilder isbn(String isbn) { this.isbn = isbn; return this; }
        public BookRequestBuilder title(String title) { this.title = title; return this; }
        public BookRequestBuilder authorId(Long authorId) { this.authorId = authorId; return this; }
        public BookRequestBuilder publisherId(Long publisherId) { this.publisherId = publisherId; return this; }
        public BookRequestBuilder categoryId(Long categoryId) { this.categoryId = categoryId; return this; }
        public BookRequestBuilder language(String language) { this.language = language; return this; }
        public BookRequestBuilder edition(String edition) { this.edition = edition; return this; }
        public BookRequestBuilder price(BigDecimal price) { this.price = price; return this; }
        public BookRequestBuilder shelfNumber(String shelfNumber) { this.shelfNumber = shelfNumber; return this; }
        public BookRequestBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public BookRequestBuilder publicationYear(Integer publicationYear) { this.publicationYear = publicationYear; return this; }
        public BookRequestBuilder pageCount(Integer pageCount) { this.pageCount = pageCount; return this; }
        public BookRequestBuilder description(String description) { this.description = description; return this; }
        public BookRequestBuilder coverImage(MultipartFile coverImage) { this.coverImage = coverImage; return this; }

        public BookRequest build() {
            return new BookRequest(isbn, title, authorId, publisherId, categoryId, language, edition,
                    price, shelfNumber, quantity, publicationYear, pageCount, description, coverImage);
        }
    }
}
