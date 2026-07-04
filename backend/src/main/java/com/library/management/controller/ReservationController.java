package com.library.management.controller;

import com.library.management.dto.request.ReservationRequest;
import com.library.management.dto.response.ApiResponse;
import com.library.management.entity.Reservation;
import com.library.management.security.UserPrincipal;
import com.library.management.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "Book reservation management APIs")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @Operation(summary = "Create reservation", description = "Reserve a book")
    public ResponseEntity<ApiResponse<Reservation>> createReservation(
            @Valid @RequestBody ReservationRequest request) {
        Reservation reservation = reservationService.createReservation(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(reservation, "Book reserved successfully"));
    }

    @PostMapping("/cancel/{reservationId}")
    @Operation(summary = "Cancel reservation")
    public ResponseEntity<ApiResponse<Void>> cancelReservation(
            @PathVariable Long reservationId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        reservationService.cancelReservation(reservationId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Reservation cancelled successfully"));
    }

    @PostMapping("/fulfill/{reservationId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('LIBRARIAN')")
    @Operation(summary = "Fulfill reservation", description = "Mark reservation as fulfilled")
    public ResponseEntity<ApiResponse<Void>> fulfillReservation(@PathVariable Long reservationId) {
        reservationService.fulfillReservation(reservationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Reservation fulfilled successfully"));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my reservations", description = "Get current user's reservations")
    public ResponseEntity<ApiResponse<List<Reservation>>> getMyReservations(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success(
                reservationService.getUserActiveReservations(currentUser.getId())));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user reservations")
    public ResponseEntity<ApiResponse<Page<Reservation>>> getUserReservations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                reservationService.getUserReservations(userId, page, size)));
    }

    @GetMapping("/book/{bookId}")
    @Operation(summary = "Get book reservations", description = "Get all reservations for a book")
    public ResponseEntity<ApiResponse<List<Reservation>>> getBookReservations(@PathVariable Long bookId) {
        return ResponseEntity.ok(ApiResponse.success(reservationService.getBookReservations(bookId)));
    }
}
