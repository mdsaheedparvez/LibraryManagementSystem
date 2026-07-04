package com.library.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "authors")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String biography;

    @Column(name = "birth_date")
    private LocalDateTime birthDate;

    @Column(length = 100)
    private String nationality;

    @Column(length = 255)
    private String imageUrl;

    @Column(length = 100)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(length = 500)
    private String website;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Author() {
    }

    public Author(Long id, String name, String biography, LocalDateTime birthDate, String nationality,
                  String imageUrl, String email, String phone, String website, boolean active,
                  LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
        this.biography = biography;
        this.birthDate = birthDate;
        this.nationality = nationality;
        this.imageUrl = imageUrl;
        this.email = email;
        this.phone = phone;
        this.website = website;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBiography() { return biography; }
    public void setBiography(String biography) { this.biography = biography; }
    public LocalDateTime getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDateTime birthDate) { this.birthDate = birthDate; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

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
        Author author = (Author) o;
        return Objects.equals(id, author.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Author(" +
                "id=" + id +
                ", name=" + name +
                ", active=" + active +
                ")";
    }

    public static AuthorBuilder builder() {
        return new AuthorBuilder();
    }

    public static class AuthorBuilder {
        private Long id;
        private String name;
        private String biography;
        private LocalDateTime birthDate;
        private String nationality;
        private String imageUrl;
        private String email;
        private String phone;
        private String website;
        private boolean active = true;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;

        AuthorBuilder() {}

        public AuthorBuilder id(Long id) { this.id = id; return this; }
        public AuthorBuilder name(String name) { this.name = name; return this; }
        public AuthorBuilder biography(String biography) { this.biography = biography; return this; }
        public AuthorBuilder birthDate(LocalDateTime birthDate) { this.birthDate = birthDate; return this; }
        public AuthorBuilder nationality(String nationality) { this.nationality = nationality; return this; }
        public AuthorBuilder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
        public AuthorBuilder email(String email) { this.email = email; return this; }
        public AuthorBuilder phone(String phone) { this.phone = phone; return this; }
        public AuthorBuilder website(String website) { this.website = website; return this; }
        public AuthorBuilder active(boolean active) { this.active = active; return this; }
        public AuthorBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public AuthorBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public AuthorBuilder deletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; return this; }

        public Author build() {
            return new Author(id, name, biography, birthDate, nationality, imageUrl, email, phone, website,
                    active, createdAt, updatedAt, deletedAt);
        }
    }
}
