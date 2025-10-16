package com.hs.backend.controller;

import com.hs.backend.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/posts/{postId}")
    public ResponseEntity<Map<String, Object>> createComment(
            @PathVariable Long postId,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails me
    ) {
        if (me == null) return ResponseEntity.status(401).build();
        String content = body.get("content");
        Map<String, Object> newComment = commentService.createComment(postId, content, me.getUsername());
        return ResponseEntity.ok(newComment);
    }

    @GetMapping("/posts/{postId}")
    public ResponseEntity<Map<String, Object>> getComments(@PathVariable Long postId) {
        List<Map<String, Object>> comments = commentService.getCommentsByPost(postId);
        return ResponseEntity.ok(Map.of("content", comments));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal UserDetails me
    ) {
        if (me == null) return ResponseEntity.status(401).build();
        commentService.deleteComment(commentId, me.getUsername());
        return ResponseEntity.noContent().build();
    }
}
