package com.bilibili.config;

import com.bilibili.entity.*;
import com.bilibili.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private VideoRepository videoRepository;
    
    @Autowired
    private DanmakuRepository danmakuRepository;
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private FollowRepository followRepository;
    
    @Autowired
    private VideoLikeRepository videoLikeRepository;
    
    @Autowired
    private FavoriteFolderRepository favoriteFolderRepository;
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private final Random random = new Random();
    
    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            System.out.println("=== 数据已存在，跳过初始化 ===");
            return;
        }
        
        System.out.println("=== 开始初始化数据 ===");
        
        List<User> users = initUsers();
        initCategories();
        List<Video> videos = initVideos(users);
        initDanmakus(users, videos);
        initComments(users, videos);
        initFollows(users);
        initLikesAndFavorites(users, videos);
        
        System.out.println("=== 数据初始化完成 ===");
    }
    
    private List<User> initUsers() {
        List<User> users = new ArrayList<>();
        
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("Admin123456"));
        admin.setNickname("管理员");
        admin.setEmail("admin@bilibili.com");
        admin.setAvatar("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cartoon%20avatar%20cute%20anime%20style%20blue%20hair%20boy&image_size=square");
        users.add(userRepository.save(admin));
        
        String[] usernames = {"user", "xiaoming", "xiaohong", "xiaolan", "xiaogang", 
                               "xiaofang", "xiaoli", "xiaowang", "xiaolu", "xiaojun"};
        String[] nicknames = {"普通用户", "小明同学", "小红酱", "小蓝", "小刚",
                               "小芳", "小李", "小王", "小陆", "小军"};
        String[] avatarPrompts = {
            "cartoon%20avatar%20cute%20anime%20style%20pink%20hair%20girl",
            "cartoon%20avatar%20anime%20school%20boy%20brown%20hair",
            "cartoon%20avatar%20cute%20girl%20red%20dress%20blonde",
            "cartoon%20avatar%20cool%20boy%20blue%20jacket%20anime",
            "cartoon%20avatar%20strong%20boy%20sport%20style%20anime",
            "cartoon%20avatar%20cute%20girl%20long%20hair%20purple%20anime",
            "cartoon%20avatar%20office%20worker%20boy%20glasses%20anime",
            "cartoon%20avatar%20tech%20guy%20computer%20anime",
            "cartoon%20avatar%20nature%20lover%20boy%20forest%20anime",
            "cartoon%20avatar%20music%20lover%20boy%20guitar%20anime"
        };
        
        for (int i = 0; i < usernames.length; i++) {
            User user = new User();
            user.setUsername(usernames[i]);
            user.setPassword(passwordEncoder.encode("User123456"));
            user.setNickname(nicknames[i]);
            user.setEmail(usernames[i] + "@bilibili.com");
            user.setAvatar("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=" + avatarPrompts[i] + "&image_size=square");
            users.add(userRepository.save(user));
        }
        
        System.out.println("已创建 " + users.size() + " 个用户");
        return users;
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
            System.out.println("已创建 " + categories.size() + " 个分类");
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
    
    private List<Video> initVideos(List<User> users) {
        List<Video> videos = new ArrayList<>();
        List<Category> categories = categoryRepository.findAll();
        
        String[] videoTitles = {
            "【4K】绝美自然风光合集，治愈心灵的美景",
            "超可爱猫咪日常合集，萌化你的心",
            "游戏大作精彩集锦，神操作合集",
            "经典动画回顾：那些年我们追过的番",
            "美食制作教程：十分钟学会做家常菜",
            "科技测评：最新旗舰手机深度体验",
            "热门音乐排行榜TOP10，循环播放一整天",
            "舞蹈教学：流行舞蹈分解动作教学",
            "【番剧推荐】本季度必追新番盘点",
            "国创崛起：优秀国产动画推荐",
            "经典电影解说：深度解读高分佳作",
            "纪录片精选：探索未知的世界",
            "编程教学：Vue3入门完整教程",
            "生活Vlog：记录平凡的一天",
            "健身教程：新手入门训练计划",
            "英语学习：实用口语表达300句",
            "旅行日记：云南之旅美好瞬间",
            "摄影技巧：手机也能拍出大片",
            "手工DIY：教你做可爱的小饰品",
            "历史科普：有趣的历史冷知识"
        };
        
        String[] videoDescriptions = {
            "收集了来自世界各地的绝美自然风光，让你足不出户也能感受大自然的魅力。包含山川湖海、日出日落、春夏秋冬四季美景。",
            "看看这些可爱的猫咪们每天都在做什么，每一秒都是治愈时刻！各种猫咪品种，各种萌态，让你一次看个够。",
            "各路大神的精彩操作合集，让你看了大呼过瘾！包含FPS、MOBA、RPG等各种类型游戏的精彩瞬间。",
            "带你回顾经典动画，唤起你童年的美好回忆。那些年我们一起追过的番，那些青春记忆。",
            "简单易学的家常菜教程，让你也能成为厨房达人。包含川菜、粤菜、家常菜等多种菜系做法。",
            "带你深入体验最新旗舰手机的各项功能，让你购机不迷路。性能、续航、拍照、系统全方位测评。",
            "最新最热门的音乐合集，让你一次听过瘾。流行、摇滚、电子、轻音乐各种风格应有尽有。",
            "详细的舞蹈分解教学，零基础也能学会热门舞蹈。韩舞、街舞、广场舞教学，总有一款适合你。",
            "盘点本季度最值得追的新番，帮你筛选好看的番剧。剧情、人设、制作全方位分析。",
            "推荐一些优秀的国产动画，支持国漫崛起！从经典到新作，看国漫如何一步步成长。",
            "带你深度解读经典电影，理解其中的深层含义。剧情分析、角色解读、幕后故事。",
            "精选优秀纪录片，带你探索这个神秘的世界。自然、人文、历史、科技各类纪录片。",
            "从零开始学习Vue3，适合新手入门的完整教程。Composition API、响应式系统、组件化开发。",
            "用镜头记录平凡的一天，生活中的小确幸也值得被记录。起床、上班、做饭、休息，平凡中见真情。",
            "新手健身入门训练计划，科学健身少走弯路。热身、力量训练、拉伸放松全套教程。",
            "实用英语口语学习，日常交流必备表达。购物、旅行、工作各种场景常用口语。",
            "云南之旅美好瞬间记录，大理、丽江、香格里拉美不胜收。风景、美食、人文全方位展示。",
            "手机摄影技巧分享，普通人也能拍出好照片。构图、光影、后期处理技巧。",
            "手工DIY教程，教你制作可爱的小饰品。材料易得，步骤简单，动手创造属于你的小美好。",
            "有趣的历史冷知识，带你了解不一样的历史。那些课本上没告诉你的历史故事。"
        };
        
        String[] coverPrompts = {
            "beautiful%20mountain%20landscape%20sunrise%20nature%20scenery",
            "cute%20orange%20cat%20sleeping%20on%20sofa%20cozy%20home",
            "epic%20gaming%20scene%20neon%20lights%20cyberpunk%20style",
            "anime%20characters%20colorful%20vibrant%20Japanese%20animation",
            "delicious%20Chinese%20home%20cooking%20steaming%20food",
            "smartphone%20technology%20review%20modern%20device",
            "music%20concert%20stage%20lights%20colorful%20performance",
            "street%20dance%20dancers%20urban%20style%20energetic",
            "Japanese%20anime%20poster%20style%20colorful%20characters",
            "Chinese%20animation%20style%20traditional%20art%20beautiful",
            "cinema%20movie%20theater%20projector%20film%20reel",
            "documentary%20nature%20exploration%20wildlife%20adventure",
            "programming%20code%20screen%20developer%20workspace%20tech",
            "lifestyle%20vlog%20camera%20recording%20daily%20life",
            "fitness%20gym%20workout%20exercise%20training%20healthy",
            "english%20learning%20books%20language%20study%20education",
            "yunnan%20travel%20landscape%20china%20beautiful%20scenery",
            "photography%20camera%20art%20creative%20visual%20lens",
            "handmade%20diy%20craft%20art%20creative%20decorative",
            "history%20ancient%20culture%20museum%20artifact%20classical"
        };
        
        String[] videoTypes = {"video", "video", "video", "video", "video", "video", "video", "video", 
                               "anime", "anime", "movie", "movie", "video", "video", "video", 
                               "video", "video", "video", "video", "video"};
        
        boolean[] isHotList = {true, true, true, true, false, true, true, false, 
                                false, false, false, false, true, false, false,
                                true, false, false, false, false};
        
        boolean[] isBannerList = {true, false, false, false, false, false, false, false,
                                   false, false, false, false, false, false, false,
                                   false, false, false, false, false};
        
        for (int i = 0; i < videoTitles.length; i++) {
            Video video = new Video();
            video.setTitle(videoTitles[i]);
            video.setDescription(videoDescriptions[i]);
            video.setCoverUrl("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=" + coverPrompts[i] + "&image_size=landscape_16_9");
            video.setVideoUrl("https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/720/Big_Buck_Bunny_720_10s_1MB.mp4");
            video.setDuration(600 + random.nextInt(3000));
            video.setCategory(categories.get(i % categories.size()));
            video.setUploader(users.get(i % users.size()));
            video.setViewCount(10000L + random.nextLong(500000));
            video.setLikeCount(500L + random.nextLong(50000));
            video.setDanmakuCount((long) random.nextInt(5000));
            video.setIsHot(isHotList[i]);
            video.setIsBanner(isBannerList[i]);
            video.setVideoType(videoTypes[i]);
            
            videos.add(videoRepository.save(video));
        }
        
        System.out.println("已创建 " + videos.size() + " 个视频");
        return videos;
    }
    
    private void initDanmakus(List<User> users, List<Video> videos) {
        String[] danmakuContents = {
            "太好看了！", "前方高能！", "哈哈哈笑死我了", "UP主加油！", "三连了！",
            "这里看哭了", "泪目", "awsl", "火钳刘明", "这个bgm是什么",
            "2024年还有人看吗？", "我来了我来了", "画面太美了", "音乐好好听",
            "学到了学到了", "收藏了", "已投币", "感谢UP主", "完美！",
            "666666", "太强了", "太可爱了吧", "猫猫好萌", "狗狗好可爱",
            "这个地方好想去", "美食看起来好好吃", "教程很详细", "讲得真好",
            "画质好评", "4K看就是爽", "弹幕护体", "前方核能", "年度最佳"
        };
        
        String[] colors = {"#ffffff", "#ff0000", "#00ff00", "#0000ff", "#ffff00", 
                           "#ff00ff", "#00ffff", "#ff6600", "#9933ff", "#33ff99"};
        
        int count = 0;
        for (Video video : videos) {
            int danmakuCount = 20 + random.nextInt(80);
            for (int i = 0; i < danmakuCount; i++) {
                Danmaku danmaku = new Danmaku();
                danmaku.setVideo(video);
                danmaku.setUser(users.get(random.nextInt(users.size())));
                danmaku.setTime((double) random.nextInt(video.getDuration()));
                danmaku.setContent(danmakuContents[random.nextInt(danmakuContents.length)]);
                danmaku.setColor(colors[random.nextInt(colors.length)]);
                danmaku.setType("scroll");
                danmaku.setFontSize(25);
                danmaku.setIsTop(false);
                
                danmakuRepository.save(danmaku);
                count++;
            }
        }
        
        System.out.println("已创建 " + count + " 条弹幕");
    }
    
    private void initComments(List<User> users, List<Video> videos) {
        String[] commentContents = {
            "这个视频太棒了，UP主真的很用心！",
            "学到了很多，感谢分享！",
            "画面质量真的很好，请问用什么设备拍的？",
            "音乐选得太好了，能分享一下歌单吗？",
            "第一次看UP主的视频，已经关注了，加油！",
            "看了三遍了，每次都有新收获！",
            "这个教程对新手太友好了，讲得很清楚",
            "请问这个软件在哪里下载呀？",
            "期待后续更新，已经收藏了",
            "UP主声音好好听，解说也很专业",
            "三连已安排，支持一下",
            "这个场景太美了，请问是在哪里拍的？",
            "看了这个视频决定也去买一个",
            "美食看起来好好吃，有机会一定要试试",
            "猫咪好可爱呀，请问是什么品种？",
            "这个知识点讲得好透彻，终于懂了",
            "推荐给了朋友，大家都觉得很棒",
            "视频时长刚刚好，不会太长也不会太短",
            "请问BGM是哪首歌？太好听了",
            "已收藏，以后还会来看"
        };
        
        int totalComments = 0;
        for (Video video : videos) {
            int commentCount = 5 + random.nextInt(15);
            
            for (int i = 0; i < commentCount; i++) {
                Comment comment = new Comment();
                comment.setVideo(video);
                comment.setUser(users.get(random.nextInt(users.size())));
                comment.setContent(commentContents[random.nextInt(commentContents.length)]);
                comment.setLikeCount((long) random.nextInt(100));
                comment.setIsTop(i == 0 && random.nextBoolean());
                comment.setHasReplies(false);
                comment.setReplyCount(0);
                
                Comment savedComment = commentRepository.save(comment);
                totalComments++;
                
                if (random.nextBoolean()) {
                    int replyCount = 1 + random.nextInt(5);
                    for (int j = 0; j < replyCount; j++) {
                        Comment reply = new Comment();
                        reply.setVideo(video);
                        reply.setUser(users.get(random.nextInt(users.size())));
                        reply.setContent(commentContents[random.nextInt(commentContents.length)]);
                        reply.setParent(savedComment);
                        reply.setReplyTo(savedComment.getUser());
                        reply.setLikeCount((long) random.nextInt(30));
                        reply.setHasReplies(false);
                        reply.setReplyCount(0);
                        
                        commentRepository.save(reply);
                        totalComments++;
                    }
                    
                    savedComment.setHasReplies(true);
                    savedComment.setReplyCount(replyCount);
                    commentRepository.save(savedComment);
                }
            }
        }
        
        System.out.println("已创建 " + totalComments + " 条评论");
    }
    
    private void initFollows(List<User> users) {
        int followCount = 0;
        for (User follower : users) {
            int followingCount = 3 + random.nextInt(8);
            for (int i = 0; i < followingCount; i++) {
                User following = users.get(random.nextInt(users.size()));
                if (!follower.getId().equals(following.getId()) && 
                    !followRepository.existsByFollowerAndFollowing(follower, following)) {
                    
                    Follow follow = new Follow();
                    follow.setFollower(follower);
                    follow.setFollowing(following);
                    follow.setIsSpecial(random.nextBoolean());
                    follow.setIsNotify(true);
                    
                    followRepository.save(follow);
                    followCount++;
                }
            }
        }
        
        System.out.println("已创建 " + followCount + " 条关注关系");
    }
    
    private void initLikesAndFavorites(List<User> users, List<Video> videos) {
        int likeCount = 0;
        int favoriteCount = 0;
        
        for (User user : users) {
            FavoriteFolder folder = new FavoriteFolder();
            folder.setUser(user);
            folder.setName("默认收藏夹");
            folder.setIsDefault(true);
            folder.setIsPublic(false);
            folder = favoriteFolderRepository.save(folder);
            
            int videoActionCount = 5 + random.nextInt(10);
            for (int i = 0; i < videoActionCount; i++) {
                Video video = videos.get(random.nextInt(videos.size()));
                
                if (random.nextBoolean() && !videoLikeRepository.existsByVideoAndUser(video, user)) {
                    VideoLike like = new VideoLike();
                    like.setVideo(video);
                    like.setUser(user);
                    videoLikeRepository.save(like);
                    likeCount++;
                    
                    video.setLikeCount(video.getLikeCount() + 1);
                    videoRepository.save(video);
                }
                
                if (random.nextBoolean() && !favoriteRepository.existsByVideoAndUser(video, user)) {
                    Favorite favorite = new Favorite();
                    favorite.setVideo(video);
                    favorite.setUser(user);
                    favorite.setFolder(folder);
                    favoriteRepository.save(favorite);
                    favoriteCount++;
                }
            }
        }
        
        System.out.println("已创建 " + likeCount + " 个点赞，" + favoriteCount + " 个收藏");
    }
}
