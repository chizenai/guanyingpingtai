package com.bilibili.repository;

import com.bilibili.entity.Coin;
import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CoinRepository extends JpaRepository<Coin, Long> {
    
    Optional<Coin> findByVideoAndUser(Video video, User user);
    
    boolean existsByVideoAndUser(Video video, User user);
    
    Long countByVideo(Video video);
}
