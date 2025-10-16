package com.hs.backend.service;

import com.hs.backend.entity.User;
import com.hs.backend.exception.BadRequestException;
import com.hs.backend.exception.ResourceNotFoundException;
import com.hs.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileUploadService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private final UserRepository userRepository;

    public String uploadProfileImage(MultipartFile file, String username) throws IOException {
        if (file.isEmpty()) throw new BadRequestException("파일이 비어있습니다");
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new BadRequestException("이미지 파일만 업로드 가능합니다");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다"));

        deleteOldProfileImage(user.getProfileImageUrl());

        String ext = file.getOriginalFilename()
                .substring(file.getOriginalFilename().lastIndexOf("."));
        String stored = UUID.randomUUID() + ext;
        Path dir = Paths.get(uploadDir);
        if (!Files.exists(dir)) Files.createDirectories(dir);
        Path path = dir.resolve(stored);
        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

        String newUrl = "/api/upload/profiles/" + stored;
        user.setProfileImageUrl(newUrl);
        userRepository.save(user);

        return newUrl;
    }

    private void deleteOldProfileImage(String imageUrl) throws IOException {
        if (imageUrl == null || !imageUrl.startsWith("/api/upload/profiles/")) return;
        String fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
        Path oldPath = Paths.get(uploadDir).resolve(fileName);
        Files.deleteIfExists(oldPath);
    }
}
