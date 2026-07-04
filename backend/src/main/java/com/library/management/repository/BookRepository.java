package com.library.management.repository;

import com.library.management.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    Optional<Book> findByIsbn(String isbn);

    Optional<Book> findByIsbnAndDeletedAtIsNull(String isbn);

    boolean existsByIsbn(String isbn);

    @Query("SELECT b FROM Book b WHERE b.deletedAt IS NULL AND b.active = true")
    Page<Book> findAllActive(Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.deletedAt IS NULL")
    Page<Book> findAllNotDeleted(Pageable pageable);

    @Query("SELECT b FROM Book b WHERE " +
            "(:search IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(b.author.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(b.publisher.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(b.category.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND b.deletedAt IS NULL")
    Page<Book> searchBooks(@Param("search") String search, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.author.id = :authorId AND b.deletedAt IS NULL")
    List<Book> findByAuthorId(@Param("authorId") Long authorId);

    @Query("SELECT b FROM Book b WHERE b.category.id = :categoryId AND b.deletedAt IS NULL")
    List<Book> findByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT b FROM Book b WHERE b.publisher.id = :publisherId AND b.deletedAt IS NULL")
    List<Book> findByPublisherId(@Param("publisherId") Long publisherId);

    @Query("SELECT b FROM Book b WHERE b.availableCopies > 0 AND b.deletedAt IS NULL AND b.active = true")
    Page<Book> findAvailableBooks(Pageable pageable);

    List<Book> findByAvailableCopiesGreaterThanAndDeletedAtIsNull(Integer availableCopies);

    long countByDeletedAtIsNullAndActiveTrue();

    @Query("SELECT COALESCE(SUM(b.availableCopies), 0) FROM Book b WHERE b.deletedAt IS NULL AND b.active = true")
    long countTotalAvailableCopies();

    @Query("SELECT b FROM Book b WHERE b.deletedAt IS NULL ORDER BY b.createdAt DESC")
    List<Book> findRecentBooks(Pageable pageable);

    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT(:query, '%')) AND b.deletedAt IS NULL")
    List<Book> findSuggestions(@Param("query") String query, Pageable pageable);
}
