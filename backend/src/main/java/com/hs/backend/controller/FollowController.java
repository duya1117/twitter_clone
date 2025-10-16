package com.hs.backend.controller;

import com.hs.backend.dto.UserResponse;
import com.hs.backend.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    @PostMapping("/{targetUserId}/follow")
    public ResponseEntity<Map<String, Object>> toggleFollow(
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal UserDetails me
    ) {
        if (me == null) return ResponseEntity.status(401).build();
        Map<String, Object> result = followService.toggleFollow(targetUserId, me.getUsername());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{targetUserId}/follow-status")
    public ResponseEntity<Map<String, Object>> getFollowStatus(
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal UserDetails me
    ) {
        if (me == null) {
            return ResponseEntity.status(401).build();
        }

        Map<String, Object> result = followService.getFollowStatus(targetUserId, me.getUsername());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<List<UserResponse>> getFollowers(@PathVariable Long userId) {
        return ResponseEntity.ok(followService.getFollowers(userId));
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<List<UserResponse>> getFollowing(@PathVariable Long userId) {
        return ResponseEntity.ok(followService.getFollowing(userId));
    }
}
