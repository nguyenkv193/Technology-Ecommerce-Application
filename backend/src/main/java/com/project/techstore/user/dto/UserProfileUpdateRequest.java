package com.project.techstore.user.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Yêu cầu cập nhật thông tin cá nhân")
public class UserProfileUpdateRequest {

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(min = 2, max = 100, message = "Họ và tên phải từ 2 đến 100 ký tự")
    @Schema(description = "Họ và tên người dùng", example = "Nguyễn Văn B")
    @JsonDeserialize(converter = FullNameConverter.class)
    private String fullName;

    @Pattern(regexp = "^$|^(0|\\+84)[35789][0-9]{8}$", message = "Số điện thoại không đúng định dạng Việt Nam")
    @Schema(description = "Số điện thoại", example = "0912345678")
    private String phone;

    @Size(max = 500000, message = "Ảnh đại diện quá lớn")
    @Schema(description = "Ảnh đại diện (URL hoặc Data URL). Gửi chuỗi rỗng để xóa ảnh")
    private String avatarUrl;
}
