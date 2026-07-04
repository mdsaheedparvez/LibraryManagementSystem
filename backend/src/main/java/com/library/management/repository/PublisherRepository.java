package com.library.management.repository;

import com.library.management.entity.Publisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PublisherRepository extends JpaRepository<Publisher, Long> {

    Optional<Publisher> findByNameAndDeletedAtIsNull(String name);

    boolean existsByNameAndDeletedAtIsNull(String name);

    @Query("SELECT p FROM Publisher p WHERE p.deletedAt IS NULL")
    Page<Publisher> findAllNotDeleted(Pageable pageable);

    @Query("SELECT p FROM Publisher p WHERE " +
            "(:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(p.city) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(p.country) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND p.deletedAt IS NULL")
    Page<Publisher> searchPublishers(@Param("search") String search, Pageable pageable);

    long countByDeletedAtIsNull();
}
