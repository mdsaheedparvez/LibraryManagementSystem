package com.library.management.controller;

import com.library.management.dto.request.SignupRequest;
import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.PagedResponse;
import com.library.management.dto.response.UserResponse;
import com.library.management.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Users", description = "User management APIs (Admin only)")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Get all users")
    public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers(page, size, sortBy, sortDir)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search users")
    public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(userService.searchUsers(query, page, size)));
    }

    @GetMapping("/role/{roleName}")
    @Operation(summary = "Get users by role")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsersByRole(@PathVariable String roleName) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUsersByRole("ROLE_" + roleName.toUpperCase())));
    }

    @PostMapping
    @Operation(summary = "Create user with role")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody SignupRequest request,
            @RequestParam(defaultValue = "STUDENT") String role) {
        UserResponse response = userService.createUser(request, "ROLE_" + role.toUpperCase());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response, "User created successfully"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id, @Valid @RequestBody SignupRequest request) {
        return ResponseEntity.ok(ApiResponse.success(userService.updateUser(id, request), "User updated successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
    }

    @PutMapping("/{id}/toggle-status")
    @Operation(summary = "Toggle user active status")
    public ResponseEntity<ApiResponse<Void>> toggleUserStatus(@PathVariable Long id) {
        userService.toggleUserStatus(id);
        return ResponseEntity.ok(ApiResponse.success(null, "User status toggled"));
    }

    @PostMapping("/{userId}/roles/{roleName}")
    @Operation(summary = "Assign role to user")
    public ResponseEntity<ApiResponse<UserResponse>> assignRole(
            @PathVariable Long userId, @PathVariable String roleName) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.assignRole(userId, "ROLE_" + roleName.toUpperCase()),
                "Role assigned successfully"));
    }

    @DeleteMapping("/{userId}/roles/{roleName}")
    @Operation(summary = "Remove role from user")
    public ResponseEntity<ApiResponse<UserResponse>> removeRole(
            @PathVariable Long userId, @PathVariable String roleName) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.removeRole(userId, "ROLE_" + roleName.toUpperCase()),
                "Role removed successfully"));
    }
}
