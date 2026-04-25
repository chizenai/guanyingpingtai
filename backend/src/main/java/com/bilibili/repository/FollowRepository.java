package com.bilibili.repository;

import com.bilibili.entity.Follow;
import com.bilibili.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {
    
    Optional<Follow> findByFollowerAndFollowing(User follower, User following);
    
    boolean existsByFollowerAndFollowing(User follower, User following);
    
    Page<Follow> findByFollowerOrderByCreatedAtDesc(User follower, Pageable pageable);
    
    Page<Follow> findByFollowingOrderByCreatedAtDesc(User following, Pageable pageable);
    
    List<Follow> findByFollower(User follower);
    
    List<Follow> findByFollowing(User following);
    
    Long countByFollower(User follower);
    
    Long countByFollowing(User following);
    
    void deleteByFollowerAndFollowing(User follower, User following);
}
