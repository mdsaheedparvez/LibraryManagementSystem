package com.library.management.repository;

import com.library.management.entity.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findByNameAndDeletedAtIsNull(String name);

    boolean existsByNameAndDeletedAtIsNull(String name);

    @Query("SELECT a FROM Author a WHERE a.deletedAt IS NULL")
    Page<Author> findAllNotDeleted(Pageable pageable);

    @Query("SELECT a FROM Author a WHERE " +
            "(:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(a.nationality) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND a.deletedAt IS NULL")
    Page<Author> searchAuthors(@Param("search") String search, Pageable pageable);

    long countByDeletedAtIsNull();
}
