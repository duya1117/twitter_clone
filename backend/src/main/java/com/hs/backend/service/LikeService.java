package com.hs.backend.service;

import com.hs.backend.entity.Like;
import com.hs.backend.entity.Post;
import com.hs.backend.entity.User;
import com.hs.backend.exception.ResourceNotFoundException;
import com.hs.backend.repository.LikeRepository;
import com.hs.backend.repository.PostRepository;
import com.hs.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public Map<String, Object> toggleLike(Long postId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("게시물을 찾을 수 없습니다"));

        Optional<Like> existing = likeRepository.findByUserAndPost(user, post);
        boolean isLiked;

        if (existing.isPresent()) {
            likeRepository.delete(existing.get());
            isLiked = false;
        } else {
            Like like = new Like();
            like.setUser(user);
            like.setPost(post);
            likeRepository.save(like);
            isLiked = true;
        }

        long likeCount = likeRepository.countByPost(post);

        Map<String, Object> result = new HashMap<>();
        result.put("isLiked", isLiked);
        result.put("likeCount", likeCount);
        return result;
    }
}
