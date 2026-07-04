package com.library.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false, length = 255)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id", nullable = false)
    private Publisher publisher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 50)
    private String language;

    @Column(length = 50)
    private String edition;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "shelf_number", length = 20)
    private String shelfNumber;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "available_copies", nullable = false)
    private Integer availableCopies;

    @Column(name = "reserved_copies")
    private Integer reservedCopies = 0;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "cover_image")
    private String coverImage;

    @Column(name = "publication_year")
    private Integer publicationYear;

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(nullable = false)
    private boolean active = true;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Book() {
    }

    public Book(Long id, String isbn, String title, Author author, Publisher publisher, Category category,
                String language, String edition, BigDecimal price, String shelfNumber, Integer quantity,
                Integer availableCopies, Integer reservedCopies, String description, String coverImage,
                Integer publicationYear, Integer pageCount, boolean active, Long version,
                LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime deletedAt) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.category = category;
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
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Author getAuthor() {
        return author;
    }

    public void setAuthor(Author author) {
        this.author = author;
    }

    public Publisher getPublisher() {
        return publisher;
    }

    public void setPublisher(Publisher publisher) {
        this.publisher = publisher;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getEdition() {
        return edition;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getShelfNumber() {
        return shelfNumber;
    }

    public void setShelfNumber(String shelfNumber) {
        this.shelfNumber = shelfNumber;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(Integer availableCopies) {
        this.availableCopies = availableCopies;
    }

    public Integer getReservedCopies() {
        return reservedCopies;
    }

    public void setReservedCopies(Integer reservedCopies) {
        this.reservedCopies = reservedCopies;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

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
        Book book = (Book) o;
        return Objects.equals(id, book.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Book(" +
                "id=" + id +
                ", isbn=" + isbn +
                ", title=" + title +
                ", active=" + active +
                ")";
    }

    public static BookBuilder builder() {
        return new BookBuilder();
    }

    public static class BookBuilder {
        private Long id;
        private String isbn;
        private String title;
        private Author author;
        private Publisher publisher;
        private Category category;
        private String language;
        private String edition;
        private BigDecimal price;
        private String shelfNumber;
        private Integer quantity;
        private Integer availableCopies;
        private Integer reservedCopies = 0;
        private String description;
        private String coverImage;
        private Integer publicationYear;
        private Integer pageCount;
        private boolean active = true;
        private Long version;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;

        BookBuilder() {
        }

        public BookBuilder id(Long id) { this.id = id; return this; }
        public BookBuilder isbn(String isbn) { this.isbn = isbn; return this; }
        public BookBuilder title(String title) { this.title = title; return this; }
        public BookBuilder author(Author author) { this.author = author; return this; }
        public BookBuilder publisher(Publisher publisher) { this.publisher = publisher; return this; }
        public BookBuilder category(Category category) { this.category = category; return this; }
        public BookBuilder language(String language) { this.language = language; return this; }
        public BookBuilder edition(String edition) { this.edition = edition; return this; }
        public BookBuilder price(BigDecimal price) { this.price = price; return this; }
        public BookBuilder shelfNumber(String shelfNumber) { this.shelfNumber = shelfNumber; return this; }
        public BookBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public BookBuilder availableCopies(Integer availableCopies) { this.availableCopies = availableCopies; return this; }
        public BookBuilder reservedCopies(Integer reservedCopies) { this.reservedCopies = reservedCopies; return this; }
        public BookBuilder description(String description) { this.description = description; return this; }
        public BookBuilder coverImage(String coverImage) { this.coverImage = coverImage; return this; }
        public BookBuilder publicationYear(Integer publicationYear) { this.publicationYear = publicationYear; return this; }
        public BookBuilder pageCount(Integer pageCount) { this.pageCount = pageCount; return this; }
        public BookBuilder active(boolean active) { this.active = active; return this; }
        public BookBuilder version(Long version) { this.version = version; return this; }
        public BookBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public BookBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public BookBuilder deletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; return this; }

        public Book build() {
            return new Book(id, isbn, title, author, publisher, category, language, edition, price,
                    shelfNumber, quantity, availableCopies, reservedCopies, description, coverImage,
                    publicationYear, pageCount, active, version, createdAt, updatedAt, deletedAt);
        }

        @Override
        public String toString() {
            return "Book.BookBuilder(" +
                    "id=" + id +
                    ", isbn=" + isbn +
                    ", title=" + title +
                    ")";
        }
    }
}
