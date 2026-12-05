package com.project.techstore.upload.controller;

import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import com.project.techstore.common.response.ApiResponse;
import com.project.techstore.upload.service.CloudinaryUploadService;
import com.project.techstore.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/uploads")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Upload Management", description = "Tải ảnh lên Cloudinary Storage")
public class UploadController {

    private final CloudinaryUploadService cloudinaryUploadService;

    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Tải ảnh lên Cloudinary và trả về URL")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadImage(
            @AuthenticationPrincipal User currentUser,
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "techstore") String folder
    ) {
        if (currentUser == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        Map<String, String> result = cloudinaryUploadService.uploadImage(file, folder);
        return ResponseEntity.ok(ApiResponse.success("Tải ảnh lên thành công", result));
    }
}
