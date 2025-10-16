package com.hs.backend.service;

import com.hs.backend.dto.UserResponse;
import com.hs.backend.entity.Follow;
import com.hs.backend.entity.User;
import com.hs.backend.exception.BadRequestException;
import com.hs.backend.exception.ResourceNotFoundException;
import com.hs.backend.repository.FollowRepository;
import com.hs.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;

    public Map<String, Object> toggleFollow(Long targetUserId, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다"));
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("대상 사용자를 찾을 수 없습니다"));

        if (currentUser.getId().equals(targetUser.getId())) {
            throw new BadRequestException("자기 자신을 팔로우할 수 없습니다");
        }

        Optional<Follow> existing = followRepository.findByFollowerAndFollowing(currentUser, targetUser);
        boolean following;

        if (existing.isPresent()) {
            followRepository.delete(existing.get());
            followRepository.flush();
            following = false;
        } else {
            Follow follow = new Follow();
            follow.setFollower(currentUser);
            follow.setFollowing(targetUser);
            followRepository.saveAndFlush(follow);
            following = true;
        }

        long followersCount = followRepository.countByFollowing(targetUser); // 이 사용자를 팔로우한 사람 수
        long followingCount = followRepository.countByFollower(targetUser);  // 이 사용자가 팔로우 중인 사람 수

        Map<String, Object> result = new HashMap<>();
        result.put("following", following);
        result.put("followersCount", followersCount);
        result.put("followingCount", followingCount);
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getFollowStatus(Long targetUserId, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다"));
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("대상 사용자를 찾을 수 없습니다"));

        boolean following = followRepository
                .findByFollowerAndFollowing(currentUser, targetUser)
                .isPresent();

        long followersCount = followRepository.countByFollowing(targetUser); // 대상의 팔로워 수
        long followingCount = followRepository.countByFollower(targetUser);  // 대상의 팔로잉 수

        Map<String, Object> result = new HashMap<>();
        result.put("following", following);
        result.put("followersCount", followersCount);
        result.put("followingCount", followingCount);
        return result;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getFollowers(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다"));

        return followRepository.findByFollowing(user).stream()
                .map(f -> UserResponse.from(f.getFollower()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getFollowing(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다"));

        return followRepository.findByFollower(user).stream()
                .map(f -> UserResponse.from(f.getFollowing()))
                .toList();
    }
}
