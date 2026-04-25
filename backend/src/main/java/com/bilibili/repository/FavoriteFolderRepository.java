package com.bilibili.repository;

import com.bilibili.entity.FavoriteFolder;
import com.bilibili.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteFolderRepository extends JpaRepository<FavoriteFolder, Long> {
    
    List<FavoriteFolder> findByUserOrderByCreatedAtAsc(User user);
    
    Optional<FavoriteFolder> findByUserAndIsDefaultTrue(User user);
    
    boolean existsByUserAndName(User user, String name);
}
