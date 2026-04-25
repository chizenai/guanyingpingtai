package com.bilibili.service;

import com.bilibili.dto.UserDTO;
import com.bilibili.entity.Follow;
import com.bilibili.entity.User;
import com.bilibili.repository.FollowRepository;
import com.bilibili.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FollowService {
    
    @Autowired
    private FollowRepository followRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Long getFollowerCount(User user) {
        return followRepository.countByFollowing(user);
    }
    
    public Long getFollowingCount(User user) {
        return followRepository.countByFollower(user);
    }
    
    public boolean isFollowing(User follower, User following) {
        return followRepository.existsByFollowerAndFollowing(follower, following);
    }
    
    public Page<UserDTO> getFollowings(User follower, Pageable pageable, User currentUser) {
        Page<Follow> follows = followRepository.findByFollowerOrderByCreatedAtDesc(follower, pageable);
        return follows.map(follow -> convertToUserDTO(follow.getFollowing(), currentUser));
    }
    
    public Page<UserDTO> getFollowers(User following, Pageable pageable, User currentUser) {
        Page<Follow> follows = followRepository.findByFollowingOrderByCreatedAtDesc(following, pageable);
        return follows.map(follow -> convertToUserDTO(follow.getFollower(), currentUser));
    }
    
    @Transactional
    public boolean toggleFollow(User follower, Long followingId) {
        User following = userRepository.findById(followingId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (follower.getId().equals(followingId)) {
            throw new RuntimeException("Cannot follow yourself");
        }
        
        if (followRepository.existsByFollowerAndFollowing(follower, following)) {
            followRepository.deleteByFollowerAndFollowing(follower, following);
            return false;
        } else {
            Follow follow = new Follow();
            follow.setFollower(follower);
            follow.setFollowing(following);
            follow.setIsSpecial(false);
            follow.setIsNotify(true);
            followRepository.save(follow);
            return true;
        }
    }
    
    private UserDTO convertToUserDTO(User user, User currentUser) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar());
        dto.setEmail(user.getEmail());
        dto.setFollowerCount(getFollowerCount(user));
        dto.setFollowingCount(getFollowingCount(user));
        
        if (currentUser != null && !currentUser.getId().equals(user.getId())) {
            dto.setIsFollowed(isFollowing(currentUser, user));
        } else {
            dto.setIsFollowed(false);
        }
        
        return dto;
    }
}
