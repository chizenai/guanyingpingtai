<template>
  <div class="play-container">
    <div class="video-section">
      <div class="video-player">
        <div class="player-placeholder">
          <img :src="video?.coverUrl" :alt="video?.title" class="player-cover" />
          <div class="player-overlay">
            <el-icon size="80" color="#fff"><VideoPlay /></el-icon>
            <p class="player-tip">点击播放视频</p>
          </div>
        </div>
      </div>
      
      <div class="video-info-section">
        <h1 class="video-title">{{ video?.title }}</h1>
        
        <div class="video-meta">
          <div class="meta-left">
            <span class="view-count">
              <el-icon><View /></el-icon>
              {{ formatNumber(video?.viewCount || 0) }}播放
            </span>
            <span class="date">
              {{ video?.createdAt ? formatDate(video.createdAt) : '' }}
            </span>
          </div>
          
          <div class="meta-right">
            <el-button type="primary" size="small" class="action-btn">
              <el-icon><Star /></el-icon>
              投币
            </el-button>
            <el-button type="primary" size="small" class="action-btn">
              <el-icon><GoodFilled /></el-icon>
              点赞 ({{ formatNumber(video?.likeCount || 0) }})
            </el-button>
            <el-button type="primary" size="small" class="action-btn">
              <el-icon><Collection /></el-icon>
              收藏
            </el-button>
            <el-button type="primary" size="small" class="action-btn">
              <el-icon><Share /></el-icon>
              分享
            </el-button>
          </div>
        </div>
        
        <div class="uploader-info">
          <el-avatar :size="48" class="uploader-avatar">
            <img :src="uploaderAvatar" alt="UP主头像" />
          </el-avatar>
          <div class="uploader-detail">
            <div class="uploader-name">
              {{ video?.uploader?.nickname || video?.uploader?.username || 'UP主' }}
            </div>
            <div class="uploader-stats">
              <span>{{ formatNumber(12580) }}粉丝</span>
            </div>
          </div>
          <el-button type="primary" size="small" class="follow-btn">+ 关注</el-button>
        </div>
        
        <div class="video-description" v-if="video?.description">
          <div class="desc-header">
            <span class="desc-title">简介</span>
            <el-button text size="small" @click="showDesc = !showDesc">
              {{ showDesc ? '收起' : '展开' }}
            </el-button>
          </div>
          <p class="desc-content" :class="{ 'desc-expanded': showDesc }">
            {{ video.description }}
          </p>
        </div>
      </div>
    </div>
    
    <div class="sidebar">
      <div class="recommend-section">
        <h3 class="section-title">相关推荐</h3>
        <div class="recommend-list">
          <div 
            v-for="item in recommendVideos" 
            :key="item.id" 
            class="recommend-item"
            @click="playVideo(item.id)"
          >
            <div class="recommend-cover">
              <img :src="item.coverUrl" :alt="item.title" />
              <div class="recommend-duration">{{ formatDuration(item.duration) }}</div>
            </div>
            <div class="recommend-info">
              <h4 class="recommend-title" :title="item.title">{{ item.title }}</h4>
              <div class="recommend-stats">
                <span>{{ formatNumber(item.viewCount) }}播放</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getVideoById, getRecommendedVideos } from '@/api/video'

const route = useRoute()
const router = useRouter()

const video = ref(null)
const recommendVideos = ref([])
const showDesc = ref(false)

const uploaderAvatar = ref('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cartoon%20avatar%20cute%20anime%20style&image_size=square')

const formatNumber = (num) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toString()
}

const formatDuration = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatDate = (date) => {
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const playVideo = (id) => {
  router.push(`/play/${id}`)
  loadVideoData()
}

const loadVideoData = async () => {
  const videoId = route.params.id
  if (!videoId) return
  
  try {
    video.value = await getVideoById(parseInt(videoId))
    if (video.value?.uploader?.avatar) {
      uploaderAvatar.value = video.value.uploader.avatar
    }
  } catch (error) {
    console.error('Failed to load video:', error)
    video.value = {
      id: parseInt(videoId),
      title: '示例视频 - 展示视频内容',
      description: '这是一个示例视频的描述，展示了视频的详细信息。视频内容丰富多彩，适合各个年龄段的观众观看。本视频采用4K超清画质，给您带来极致的视觉体验。',
      coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=beautiful%20nature%20landscape%20video%20thumbnail&image_size=landscape_16_9',
      viewCount: 125800,
      likeCount: 8900,
      danmakuCount: 2340,
      duration: 1250,
      createdAt: '2024-01-15',
      uploader: {
        nickname: '视频创作者',
        username: 'creator'
      }
    }
  }
}

const loadRecommendVideos = async () => {
  try {
    const result = await getRecommendedVideos()
    recommendVideos.value = result.slice(0, 10)
  } catch (error) {
    console.error('Failed to load recommend videos:', error)
    recommendVideos.value = generateMockRecommendVideos()
  }
}

const generateMockRecommendVideos = () => {
  const titles = [
    '【4K】绝美自然风光合集',
    '超可爱猫咪日常',
    '游戏大神精彩操作集锦',
    '经典动画回顾',
    '美食制作教程',
    '科技产品深度测评',
    '热门音乐排行榜',
    '流行舞蹈教学'
  ]
  
  return titles.map((title, index) => ({
    id: index + 200,
    title,
    coverUrl: `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(title)}&image_size=landscape_16_9`,
    duration: Math.floor(Math.random() * 3600) + 60,
    viewCount: Math.floor(Math.random() * 500000) + 1000
  }))
}

onMounted(() => {
  loadVideoData()
  loadRecommendVideos()
})
</script>

<style scoped>
.play-container {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 24px;
  width: 100%;
}

.video-section {
  min-width: 0;
}

.video-player {
  width: 100%;
  aspect-ratio: 16/9;
  background: #000;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}

.player-placeholder {
  width: 100%;
  height: 100%;
  position: relative;
  cursor: pointer;
}

.player-cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.player-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.player-placeholder:hover .player-overlay {
  background: rgba(0,0,0,0.5);
}

.player-tip {
  color: #fff;
  font-size: 16px;
  margin-top: 12px;
}

.video-info-section {
  margin-top: 20px;
  background: #fff;
  border-radius: 12px;
  padding: 20px;
}

.video-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin: 0 0 16px;
  line-height: 1.5;
}

.video-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 16px;
}

.meta-left {
  display: flex;
  gap: 16px;
  color: #999;
  font-size: 14px;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-right {
  display: flex;
  gap: 8px;
}

.action-btn {
  border-radius: 20px;
  background: #FB7299;
  border: none;
}

.action-btn:hover {
  background: #FF9A9E;
}

.uploader-info {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.uploader-detail {
  flex: 1;
}

.uploader-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.uploader-stats {
  font-size: 13px;
  color: #999;
}

.follow-btn {
  border-radius: 20px;
  background: #FB7299;
  border: none;
}

.video-description {
  background: #f9f9f9;
  border-radius: 8px;
  padding: 16px;
}

.desc-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.desc-title {
  font-size: 14px;
  font-weight: 500;
  color: #666;
}

.desc-content {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.desc-expanded {
  display: block;
  -webkit-line-clamp: unset;
}

.sidebar {
  min-width: 0;
}

.recommend-section {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin: 0 0 16px;
}

.recommend-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recommend-item {
  display: flex;
  gap: 12px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.recommend-item:hover {
  opacity: 0.8;
}

.recommend-cover {
  position: relative;
  width: 140px;
  min-width: 140px;
  aspect-ratio: 16/9;
  border-radius: 6px;
  overflow: hidden;
  background: #f0f0f0;
}

.recommend-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.recommend-duration {
  position: absolute;
  bottom: 4px;
  right: 4px;
  background: rgba(0,0,0,0.7);
  color: #fff;
  font-size: 11px;
  padding: 1px 4px;
  border-radius: 2px;
}

.recommend-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.recommend-title {
  font-size: 13px;
  font-weight: 500;
  color: #333;
  margin: 0 0 6px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.recommend-stats {
  font-size: 12px;
  color: #999;
  margin-top: auto;
}
</style>
