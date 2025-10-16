package com.hs.backend.service;

import com.hs.backend.dto.UserResponse;
import com.hs.backend.entity.Comment;
import com.hs.backend.entity.Post;
import com.hs.backend.entity.User;
import com.hs.backend.exception.ResourceNotFoundException;
import com.hs.backend.repository.CommentRepository;
import com.hs.backend.repository.PostRepository;
import com.hs.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    // 댓글 생성
    public Map<String, Object> createComment(Long postId, String content, String username) {
        if (content == null || content.isBlank())
            throw new IllegalArgumentException("댓글 내용은 비워둘 수 없습니다");

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("게시물을 찾을 수 없습니다"));

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setAuthor(user);
        comment.setPost(post);

        Comment saved = commentRepository.save(comment);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("id", saved.getId());
        resp.put("content", saved.getContent());
        resp.put("author", UserResponse.from(user));
        resp.put("createdAt", saved.getCreatedAt());
        return resp;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getCommentsByPost(Long postId) {
        List<Comment> comments = commentRepository.findByPostId(postId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Comment c : comments) {
            User author = c.getAuthor();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("content", c.getContent());
            m.put("author", author != null ? UserResponse.from(author) : new HashMap<>());
            m.put("createdAt", c.getCreatedAt());
            result.add(m);
        }

        return result;
    }

    public void deleteComment(Long commentId, String username) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("댓글을 찾을 수 없습니다"));
        if (!comment.getAuthor().getUsername().equals(username))
            throw new RuntimeException("댓글을 삭제할 권한이 없습니다");
        commentRepository.delete(comment);
    }
}
