package com.library.management.repository;

import com.library.management.entity.Fine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {

    List<Fine> findByUserId(Long userId);

    Page<Fine> findByUserId(Long userId, Pageable pageable);

    List<Fine> findByStatus(Fine.FineStatus status);

    long countByStatus(Fine.FineStatus status);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") Fine.FineStatus status);

    Page<Fine> findByUserIdAndStatus(Long userId, Fine.FineStatus status, Pageable pageable);
}
