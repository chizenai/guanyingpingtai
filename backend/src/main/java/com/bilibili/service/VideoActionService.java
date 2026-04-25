package com.bilibili.service;

import com.bilibili.dto.VideoActionDTO;
import com.bilibili.entity.Coin;
import com.bilibili.entity.Favorite;
import com.bilibili.entity.FavoriteFolder;
import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import com.bilibili.entity.VideoLike;
import com.bilibili.repository.CoinRepository;
import com.bilibili.repository.FavoriteFolderRepository;
import com.bilibili.repository.FavoriteRepository;
import com.bilibili.repository.UserRepository;
import com.bilibili.repository.VideoLikeRepository;
import com.bilibili.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VideoActionService {
    
    @Autowired
    private VideoLikeRepository videoLikeRepository;
    
    @Autowired
    private CoinRepository coinRepository;
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private FavoriteFolderRepository favoriteFolderRepository;
    
    @Autowired
    private VideoRepository videoRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public VideoActionDTO getVideoActions(Long videoId, User user) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        
        VideoActionDTO dto = new VideoActionDTO();
        dto.setVideoId(videoId);
        dto.setLikeCount(video.getLikeCount());
        
        if (user != null) {
            dto.setIsLiked(videoLikeRepository.existsByVideoAndUser(video, user));
            dto.setIsCoined(coinRepository.existsByVideoAndUser(video, user));
            dto.setIsFavorited(favoriteRepository.existsByVideoAndUser(video, user));
        } else {
            dto.setIsLiked(false);
            dto.setIsCoined(false);
            dto.setIsFavorited(false);
        }
        
        dto.setCoinCount(coinRepository.countByVideo(video));
        dto.setFavoriteCount(favoriteRepository.countByVideo(video));
        
        return dto;
    }
    
    @Transactional
    public boolean toggleLike(Long videoId, User user) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        
        if (videoLikeRepository.existsByVideoAndUser(video, user)) {
            videoLikeRepository.deleteByVideoAndUser(video, user);
            video.setLikeCount(Math.max(0, video.getLikeCount() - 1));
            videoRepository.save(video);
            return false;
        } else {
            VideoLike like = new VideoLike();
            like.setVideo(video);
            like.setUser(user);
            videoLikeRepository.save(like);
            video.setLikeCount(video.getLikeCount() + 1);
            videoRepository.save(video);
            return true;
        }
    }
    
    @Transactional
    public boolean giveCoin(Long videoId, User user, Integer count) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        
        if (coinRepository.existsByVideoAndUser(video, user)) {
            throw new RuntimeException("Already gave coin to this video");
        }
        
        Coin coin = new Coin();
        coin.setVideo(video);
        coin.setUser(user);
        coin.setCount(count != null ? count : 1);
        coinRepository.save(coin);
        
        return true;
    }
    
    @Transactional
    public boolean toggleFavorite(Long videoId, User user, Long folderId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        
        if (favoriteRepository.existsByVideoAndUser(video, user)) {
            favoriteRepository.deleteByVideoAndUser(video, user);
            return false;
        } else {
            Favorite favorite = new Favorite();
            favorite.setVideo(video);
            favorite.setUser(user);
            
            if (folderId != null) {
                FavoriteFolder folder = favoriteFolderRepository.findById(folderId)
                        .orElseThrow(() -> new RuntimeException("Folder not found"));
                if (!folder.getUser().getId().equals(user.getId())) {
                    throw new RuntimeException("Not authorized to use this folder");
                }
                favorite.setFolder(folder);
            } else {
                FavoriteFolder defaultFolder = favoriteFolderRepository.findByUserAndIsDefaultTrue(user)
                        .orElseGet(() -> createDefaultFolder(user));
                favorite.setFolder(defaultFolder);
            }
            
            favoriteRepository.save(favorite);
            return true;
        }
    }
    
    private FavoriteFolder createDefaultFolder(User user) {
        FavoriteFolder folder = new FavoriteFolder();
        folder.setUser(user);
        folder.setName("默认收藏夹");
        folder.setIsDefault(true);
        folder.setIsPublic(false);
        return favoriteFolderRepository.save(folder);
    }
}
