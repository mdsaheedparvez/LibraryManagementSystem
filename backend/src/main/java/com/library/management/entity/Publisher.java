package com.library.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "publishers")
public class Publisher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 255)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(length = 100)
    private String country;

    @Column(name = "zip_code", length = 20)
    private String zipCode;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String email;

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

    public Publisher() {
    }

    public Publisher(Long id, String name, String address, String city, String state, String country,
                     String zipCode, String phone, String email, String website, boolean active,
                     LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime deletedAt) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.state = state;
        this.country = country;
        this.zipCode = zipCode;
        this.phone = phone;
        this.email = email;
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
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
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
        Publisher publisher = (Publisher) o;
        return Objects.equals(id, publisher.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Publisher(" +
                "id=" + id +
                ", name=" + name +
                ", active=" + active +
                ")";
    }

    public static PublisherBuilder builder() {
        return new PublisherBuilder();
    }

    public static class PublisherBuilder {
        private Long id;
        private String name;
        private String address;
        private String city;
        private String state;
        private String country;
        private String zipCode;
        private String phone;
        private String email;
        private String website;
        private boolean active = true;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;

        PublisherBuilder() {}

        public PublisherBuilder id(Long id) { this.id = id; return this; }
        public PublisherBuilder name(String name) { this.name = name; return this; }
        public PublisherBuilder address(String address) { this.address = address; return this; }
        public PublisherBuilder city(String city) { this.city = city; return this; }
        public PublisherBuilder state(String state) { this.state = state; return this; }
        public PublisherBuilder country(String country) { this.country = country; return this; }
        public PublisherBuilder zipCode(String zipCode) { this.zipCode = zipCode; return this; }
        public PublisherBuilder phone(String phone) { this.phone = phone; return this; }
        public PublisherBuilder email(String email) { this.email = email; return this; }
        public PublisherBuilder website(String website) { this.website = website; return this; }
        public PublisherBuilder active(boolean active) { this.active = active; return this; }
        public PublisherBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public PublisherBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public PublisherBuilder deletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; return this; }

        public Publisher build() {
            return new Publisher(id, name, address, city, state, country, zipCode, phone, email, website,
                    active, createdAt, updatedAt, deletedAt);
        }
    }
}
