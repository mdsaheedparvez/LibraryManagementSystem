package com.library.management.controller;

import com.library.management.dto.request.UpdateProfileRequest;
import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.UserResponse;
import com.library.management.security.UserPrincipal;
import com.library.management.service.AuthService;
import com.library.management.util.FileUploadUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@Tag(name = "Profile", description = "User profile management APIs")
public class ProfileController {

    private final AuthService authService;
    private final FileUploadUtil fileUploadUtil;

    public ProfileController(AuthService authService, FileUploadUtil fileUploadUtil) {
        this.authService = authService;
        this.fileUploadUtil = fileUploadUtil;
    }

    @GetMapping
    @Operation(summary = "Get my profile")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success(authService.getProfile(currentUser.getId())));
    }

    @PutMapping
    @Operation(summary = "Update my profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                authService.updateProfile(currentUser.getId(), request), "Profile updated successfully"));
    }

    @PostMapping("/upload-image")
    @Operation(summary = "Upload profile image")
    public ResponseEntity<ApiResponse<String>> uploadProfileImage(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam("file") MultipartFile file) {
        String imageUrl = fileUploadUtil.uploadFile(file, "profiles");
        return ResponseEntity.ok(ApiResponse.success(imageUrl, "Profile image uploaded successfully"));
    }
}
