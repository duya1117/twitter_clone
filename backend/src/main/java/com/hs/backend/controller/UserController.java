package com.hs.backend.controller;

import com.hs.backend.dto.UserRequest;
import com.hs.backend.dto.UserResponse;
import com.hs.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserProfile(userId));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(
            @RequestBody UserRequest request,
            @AuthenticationPrincipal UserDetails me
    ) {
        if (me == null) {
            return ResponseEntity.status(401).build();
        }
        UserResponse updated = userService.updateProfile(me.getUsername(), request);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{userId}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long userId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword
    ) {
        userService.changePassword(userId, oldPassword, newPassword);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal UserDetails me) {
        if (me == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(userService.getMe(me.getUsername()));
    }
}
