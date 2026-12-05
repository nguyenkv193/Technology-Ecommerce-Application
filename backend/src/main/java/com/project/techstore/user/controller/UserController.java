package com.project.techstore.user.controller;

import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.common.dto.PageResponse;
import com.project.techstore.common.response.ApiResponse;
import com.project.techstore.user.dto.*;
import com.project.techstore.user.entity.Role;
import com.project.techstore.user.entity.User;
import com.project.techstore.user.entity.UserStatus;
import com.project.techstore.user.repository.PointTransactionRepository;
import com.project.techstore.user.service.AddressService;
import com.project.techstore.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "User Management", description = "Quản lý thông tin tài khoản cá nhân và sổ địa chỉ giao hàng")
public class UserController {

    private final UserService userService;
    private final AddressService addressService;
    private final PointTransactionRepository pointTransactionRepository;

    private User ensureAuthenticated(User currentUser) {
        if (currentUser == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return currentUser;
    }

    // ==========================================
    // USER PROFILE
    // ==========================================

    @GetMapping("/profile")
    @Operation(summary = "Xem thông tin cá nhân của người dùng hiện tại")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ApiResponse.success(userService.getProfile(ensureAuthenticated(currentUser).getId())));
    }

    @PutMapping("/profile")
    @Operation(summary = "Cập nhật thông tin cá nhân (Họ tên, số điện thoại)")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody UserProfileUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin thành công", userService.updateProfile(ensureAuthenticated(currentUser).getId(), request)));
    }

    @PostMapping("/change-password")
    @Operation(summary = "Đổi mật khẩu tài khoản")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        userService.changePassword(ensureAuthenticated(currentUser).getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công", null));
    }

    @GetMapping("/me/points-history")
    @Operation(summary = "Lấy lịch sử biến động điểm thưởng TechRewards của người dùng hiện tại")
    public ResponseEntity<ApiResponse<List<PointTransactionResponse>>> getMyPointsHistory(
            @AuthenticationPrincipal User currentUser
    ) {
        Long userId = ensureAuthenticated(currentUser).getId();
        List<PointTransactionResponse> history = pointTransactionRepository
                .findTop50ByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(PointTransactionResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    // ==========================================
    // ADDRESS BOOK
    // ==========================================

    @GetMapping("/addresses")
    @Operation(summary = "Lấy danh sách sổ địa chỉ của người dùng")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAddresses(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ApiResponse.success(addressService.getUserAddresses(ensureAuthenticated(currentUser).getId())));
    }

    @PostMapping("/addresses")
    @Operation(summary = "Thêm địa chỉ giao hàng mới")
    public ResponseEntity<ApiResponse<AddressResponse>> createAddress(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody AddressRequest request
    ) {
        AddressResponse created = addressService.createAddress(ensureAuthenticated(currentUser).getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Đã thêm địa chỉ mới", created));
    }

    @PutMapping("/addresses/{id}")
    @Operation(summary = "Cập nhật thông tin địa chỉ giao hàng")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request
    ) {
        AddressResponse updated = addressService.updateAddress(ensureAuthenticated(currentUser).getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật địa chỉ", updated));
    }

    @DeleteMapping("/addresses/{id}")
    @Operation(summary = "Xóa địa chỉ giao hàng")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id
    ) {
        addressService.deleteAddress(ensureAuthenticated(currentUser).getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa địa chỉ thành công", null));
    }

    @PatchMapping("/addresses/{id}/default")
    @Operation(summary = "Thiết lập địa chỉ mặc định")
    public ResponseEntity<ApiResponse<AddressResponse>> setDefaultAddress(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id
    ) {
        AddressResponse defaultAddress = addressService.setDefaultAddress(ensureAuthenticated(currentUser).getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Đã đặt làm địa chỉ mặc định", defaultAddress));
    }

    // ==========================================
    // ADMIN USER MANAGEMENT
    // ==========================================

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lấy danh sách tài khoản người dùng có tìm kiếm & lọc (Admin)")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsersForAdmin(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.getAllUsersForAdmin(keyword, role, status, page, size)
        ));
    }

    @PatchMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cập nhật vai trò hoặc trạng thái khóa/mở khóa tài khoản (Admin)")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserByAdmin(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id,
            @Valid @RequestBody AdminUpdateUserRequest request
    ) {
        User admin = ensureAuthenticated(currentUser);
        UserResponse updated = userService.updateUserByAdmin(admin.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật tài khoản người dùng", updated));
    }
}
