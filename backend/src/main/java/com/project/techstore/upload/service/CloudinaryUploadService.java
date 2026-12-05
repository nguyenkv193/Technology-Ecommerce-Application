package com.project.techstore.upload.service;

import com.project.techstore.common.exception.AppException;
import com.project.techstore.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
public class CloudinaryUploadService {

    private static final long MAX_FILE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_FOLDERS = Set.of("techstore", "avatars", "products", "banners", "brands");

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${cloudinary.api-key:}")
    private String apiKey;

    @Value("${cloudinary.api-secret:}")
    private String apiSecret;

    @SuppressWarnings("unchecked")
    public Map<String, String> uploadImage(MultipartFile file, String folder) {
        if (!isConfigured()) {
            throw new AppException(ErrorCode.INVALID_REQUEST,
                    "Cloudinary chưa được cấu hình (thiếu CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY hoặc CLOUDINARY_API_SECRET)");
        }
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Vui lòng chọn file ảnh để tải lên");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Chỉ hỗ trợ định dạng ảnh hợp lệ");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Dung lượng ảnh tối đa là 5MB");
        }

        String safeFolder = (folder != null && ALLOWED_FOLDERS.contains(folder.trim().toLowerCase()))
                ? "techstore/" + folder.trim().toLowerCase()
                : "techstore";

        try {
            long timestamp = Instant.now().getEpochSecond();
            String paramsToSign = "folder=" + safeFolder + "&timestamp=" + timestamp + apiSecret.trim();
            String signature = sha1Hex(paramsToSign);

            String originalFilename = StringUtils.hasText(file.getOriginalFilename())
                    ? file.getOriginalFilename()
                    : "image.jpg";

            ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return originalFilename;
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileResource);
            body.add("api_key", apiKey.trim());
            body.add("timestamp", String.valueOf(timestamp));
            body.add("folder", safeFolder);
            body.add("signature", signature);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            String uploadUrl = "https://api.cloudinary.com/v1_1/" + cloudName.trim() + "/image/upload";
            ResponseEntity<Map> response = restTemplate.postForEntity(uploadUrl, new HttpEntity<>(body, headers), Map.class);
            Map<String, Object> respBody = response.getBody();
            if (respBody == null || respBody.get("secure_url") == null) {
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR, "Không nhận được URL ảnh từ Cloudinary");
            }

            return Map.of(
                    "url", String.valueOf(respBody.get("secure_url")),
                    "publicId", respBody.get("public_id") != null ? String.valueOf(respBody.get("public_id")) : ""
            );
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi tải ảnh lên Cloudinary: {}", e.getMessage());
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR, "Không thể tải ảnh lên Cloudinary: " + e.getMessage());
        }
    }

    private boolean isConfigured() {
        return StringUtils.hasText(cloudName)
                && StringUtils.hasText(apiKey)
                && StringUtils.hasText(apiSecret)
                && !cloudName.startsWith("your_")
                && !apiKey.startsWith("your_")
                && !apiSecret.startsWith("your_");
    }

    private String sha1Hex(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
