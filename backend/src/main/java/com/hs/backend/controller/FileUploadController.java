package com.hs.backend.controller;

import com.hs.backend.exception.ResourceNotFoundException;
import com.hs.backend.service.FileUploadService;
import com.hs.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileUploadService fileUploadService;
    private final UserService userService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostMapping("/profile-image")
    public ResponseEntity<Map<String, String>> uploadProfileImage(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails me
    ) throws IOException {
        if (me == null) {
            return ResponseEntity.status(401).build();
        }
        String url = fileUploadService.uploadProfileImage(file, me.getUsername());
        return ResponseEntity.ok(Map.of("url", url));
    }

    @GetMapping("/profiles/{filename:.+}")
    public ResponseEntity<Resource> serve(@PathVariable String filename) throws IOException {
        Path path = Paths.get(uploadDir).toAbsolutePath().resolve(filename).normalize();

        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("파일을 찾을 수 없습니다");
        }

        Resource resource = new UrlResource(path.toUri());
        String contentType = Files.probeContentType(path);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }
}
