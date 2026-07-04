package com.library.management.repository;

import com.library.management.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserIdAndStatus(Long userId, Reservation.ReservationStatus status);

    Page<Reservation> findByUserId(Long userId, Pageable pageable);

    long countByBookIdAndStatus(Long bookId, Reservation.ReservationStatus status);

    Optional<Reservation> findByBookIdAndUserIdAndStatus(Long bookId, Long userId, Reservation.ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.book.id = :bookId AND r.status = :status ORDER BY r.queuePosition ASC")
    List<Reservation> findByBookIdAndStatusOrderByQueuePosition(@Param("bookId") Long bookId, @Param("status") Reservation.ReservationStatus status);

    long countByStatus(Reservation.ReservationStatus status);

    @Query("SELECT MAX(r.queuePosition) FROM Reservation r WHERE r.book.id = :bookId")
    Integer findMaxQueuePositionByBookId(@Param("bookId") Long bookId);
}
