package com.bilibili.config;

import com.bilibili.entity.Category;
import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import com.bilibili.repository.CategoryRepository;
import com.bilibili.repository.UserRepository;
import com.bilibili.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private VideoRepository videoRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        initUsers();
        initCategories();
        initVideos();
    }
    
    private void initUsers() {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setNickname("管理员");
            admin.setEmail("admin@bilibili.com");
            admin.setAvatar("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cartoon%20avatar%20cute%20anime%20style%20blue%20hair&image_size=square");
            userRepository.save(admin);
            
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setNickname("普通用户");
            user.setEmail("user@bilibili.com");
            user.setAvatar("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cartoon%20avatar%20cute%20anime%20style%20pink%20hair&image_size=square");
            userRepository.save(user);
        }
    }
    
    private void initCategories() {
        if (categoryRepository.count() == 0) {
            List<Category> categories = new ArrayList<>();
            
            categories.add(createCategory("动画", "🎬", 1, "video"));
            categories.add(createCategory("游戏", "🎮", 2, "video"));
            categories.add(createCategory("音乐", "🎵", 3, "video"));
            categories.add(createCategory("舞蹈", "💃", 4, "video"));
            categories.add(createCategory("科技", "🔧", 5, "video"));
            categories.add(createCategory("生活", "🏠", 6, "video"));
            categories.add(createCategory("美食", "🍜", 7, "video"));
            categories.add(createCategory("动物", "🐱", 8, "video"));
            categories.add(createCategory("汽车", "🚗", 9, "video"));
            categories.add(createCategory("时尚", "👗", 10, "video"));
            categories.add(createCategory("娱乐", "🎭", 11, "video"));
            categories.add(createCategory("影视", "📺", 12, "video"));
            
            categories.add(createCategory("番剧", "📚", 1, "anime"));
            categories.add(createCategory("国创", "🇨🇳", 2, "anime"));
            
            categories.add(createCategory("电影", "🎥", 1, "movie"));
            categories.add(createCategory("纪录片", "📹", 2, "movie"));
            
            categories.add(createCategory("游戏直播", "🎯", 1, "live"));
            categories.add(createCategory("娱乐直播", "🎤", 2, "live"));
            
            categoryRepository.saveAll(categories);
        }
    }
    
    private Category createCategory(String name, String icon, int sort, String type) {
        Category category = new Category();
        category.setName(name);
        category.setIcon(icon);
        category.setSortOrder(sort);
        category.setType(type);
        return category;
    }
    
    private void initVideos() {
        if (videoRepository.count() == 0) {
            User uploader = userRepository.findByUsername("admin").orElse(null);
            List<Category> categories = categoryRepository.findAll();
            
            if (uploader != null && !categories.isEmpty()) {
                List<Video> videos = new ArrayList<>();
                
                videos.add(createVideo("【4K】绝美自然风光合集，治愈心灵的美景", 
                    "收集了来自世界各地的绝美自然风光，让你足不出户也能感受大自然的魅力。",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=beautiful%20mountain%20landscape%20sunrise%20nature%20scenery&image_size=landscape_16_9",
                    true, true, 152000L, 8900L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("生活")).findFirst().orElse(null), "video"));
                
                videos.add(createVideo("超可爱猫咪日常合集，萌化你的心", 
                    "看看这些可爱的猫咪们每天都在做什么，每一秒都是治愈时刻！",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cute%20orange%20cat%20sleeping%20on%20sofa%20cozy%20home&image_size=landscape_16_9",
                    true, false, 289000L, 15600L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("动物")).findFirst().orElse(null), "video"));
                
                videos.add(createVideo("游戏大作精彩集锦，神操作合集", 
                    "各路大神的精彩操作合集，让你看了大呼过瘾！",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=epic%20gaming%20scene%20neon%20lights%20cyberpunk%20style&image_size=landscape_16_9",
                    true, false, 456000L, 32000L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("游戏")).findFirst().orElse(null), "video"));
                
                videos.add(createVideo("经典动画回顾：那些年我们追过的番", 
                    "带你回顾经典动画，唤起你童年的美好回忆。",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=anime%20characters%20colorful%20vibrant%20Japanese%20animation&image_size=landscape_16_9",
                    false, false, 123000L, 5600L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("动画")).findFirst().orElse(null), "video"));
                
                videos.add(createVideo("美食制作教程：十分钟学会做家常菜", 
                    "简单易学的家常菜教程，让你也能成为厨房达人。",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=delicious%20Chinese%20home%20cooking%20steaming%20food&image_size=landscape_16_9",
                    false, false, 89000L, 3200L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("美食")).findFirst().orElse(null), "video"));
                
                videos.add(createVideo("科技测评：最新旗舰手机深度体验", 
                    "带你深入体验最新旗舰手机的各项功能，让你购机不迷路。",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=smartphone%20technology%20review%20modern%20device&image_size=landscape_16_9",
                    false, false, 234000L, 12000L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("科技")).findFirst().orElse(null), "video"));
                
                videos.add(createVideo("热门音乐排行榜TOP10，循环播放一整天", 
                    "最新最热门的音乐合集，让你一次听过瘾。",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=music%20concert%20stage%20lights%20colorful%20performance&image_size=landscape_16_9",
                    false, false, 567000L, 45000L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("音乐")).findFirst().orElse(null), "video"));
                
                videos.add(createVideo("舞蹈教学：流行舞蹈分解动作教学", 
                    "详细的舞蹈分解教学，零基础也能学会热门舞蹈。",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=street%20dance%20dancers%20urban%20style%20energetic&image_size=landscape_16_9",
                    false, false, 156000L, 8900L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("舞蹈")).findFirst().orElse(null), "video"));
                
                videos.add(createVideo("【番剧推荐】本季度必追新番盘点", 
                    "盘点本季度最值得追的新番，帮你筛选好看的番剧。",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Japanese%20anime%20poster%20style%20colorful%20characters&image_size=landscape_16_9",
                    false, false, 345000L, 28000L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("番剧")).findFirst().orElse(null), "anime"));
                
                videos.add(createVideo("国创崛起：优秀国产动画推荐", 
                    "推荐一些优秀的国产动画，支持国漫崛起！",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Chinese%20animation%20style%20traditional%20art%20beautiful&image_size=landscape_16_9",
                    false, false, 189000L, 15000L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("国创")).findFirst().orElse(null), "anime"));
                
                videos.add(createVideo("经典电影解说：深度解读高分佳作", 
                    "带你深度解读经典电影，理解其中的深层含义。",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cinema%20movie%20theater%20projector%20film%20reel&image_size=landscape_16_9",
                    false, false, 456000L, 35000L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("电影")).findFirst().orElse(null), "movie"));
                
                videos.add(createVideo("纪录片精选：探索未知的世界", 
                    "精选优秀纪录片，带你探索这个神秘的世界。",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=documentary%20nature%20exploration%20wildlife%20adventure&image_size=landscape_16_9",
                    false, false, 234000L, 18000L, uploader, 
                    categories.stream().filter(c -> c.getName().equals("纪录片")).findFirst().orElse(null), "movie"));
                
                videoRepository.saveAll(videos);
            }
        }
    }
    
    private Video createVideo(String title, String description, String coverUrl, 
                              boolean isHot, boolean isBanner, long viewCount, long likeCount,
                              User uploader, Category category, String videoType) {
        Video video = new Video();
        video.setTitle(title);
        video.setDescription(description);
        video.setCoverUrl(coverUrl);
        video.setDuration((int) (Math.random() * 3600) + 60);
        video.setCategory(category);
        video.setUploader(uploader);
        video.setViewCount(viewCount);
        video.setLikeCount(likeCount);
        video.setDanmakuCount((long) (Math.random() * 5000));
        video.setIsHot(isHot);
        video.setIsBanner(isBanner);
        video.setVideoType(videoType);
        return video;
    }
}
