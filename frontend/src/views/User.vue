<template>
  <div class="user-container">
    <div class="user-header">
      <div class="user-profile">
        <el-avatar :size="100" class="user-avatar">
          <img :src="userStore.userInfo?.avatar || defaultAvatar" alt="头像" />
        </el-avatar>
        <div class="user-info">
          <h2 class="user-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h2>
          <p class="user-username">@{{ userStore.userInfo?.username }}</p>
          <p class="user-email" v-if="userStore.userInfo?.email">
            <el-icon><Message /></el-icon>
            {{ userStore.userInfo?.email }}
          </p>
        </div>
      </div>
    </div>
    
    <div class="user-stats">
      <div class="stat-item">
        <span class="stat-value">{{ formatNumber(1258) }}</span>
        <span class="stat-label">关注</span>
      </div>
      <div class="stat-item">
        <span class="stat-value">{{ formatNumber(32560) }}</span>
        <span class="stat-label">粉丝</span>
      </div>
      <div class="stat-item">
        <span class="stat-value">{{ formatNumber(156800) }}</span>
        <span class="stat-label">获赞</span>
      </div>
    </div>
    
    <div class="user-content">
      <el-tabs v-model="activeTab" class="user-tabs">
        <el-tab-pane label="我的视频" name="videos">
          <div class="video-grid">
            <el-empty v-if="myVideos.length === 0" description="还没有上传视频" />
            <div 
              v-for="video in myVideos" 
              :key="video.id" 
              class="video-card"
              @click="goToPlay(video.id)"
            >
              <div class="video-cover">
                <img :src="video.coverUrl" :alt="video.title" />
                <div class="video-duration">{{ formatDuration(video.duration) }}</div>
              </div>
              <div class="video-info">
                <h4 class="video-title" :title="video.title">{{ video.title }}</h4>
                <div class="video-stats">
                  <span><el-icon><View /></el-icon> {{ formatNumber(video.viewCount) }}</span>
                  <span><el-icon><ChatDotRound /></el-icon> {{ formatNumber(video.danmakuCount) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="历史记录" name="history">
          <div class="video-grid">
            <el-empty v-if="historyVideos.length === 0" description="暂无观看历史" />
            <div 
              v-for="video in historyVideos" 
              :key="video.id" 
              class="video-card"
              @click="goToPlay(video.id)"
            >
              <div class="video-cover">
                <img :src="video.coverUrl" :alt="video.title" />
                <div class="video-progress">
                  <div class="progress-bar" :style="{ width: video.progress + '%' }"></div>
                </div>
              </div>
              <div class="video-info">
                <h4 class="video-title" :title="video.title">{{ video.title }}</h4>
                <div class="video-stats">
                  <span>观看至 {{ formatDuration(video.watchedTime) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="我的收藏" name="favorites">
          <div class="video-grid">
            <el-empty v-if="favoriteVideos.length === 0" description="暂无收藏视频" />
            <div 
              v-for="video in favoriteVideos" 
              :key="video.id" 
              class="video-card"
              @click="goToPlay(video.id)"
            >
              <div class="video-cover">
                <img :src="video.coverUrl" :alt="video.title" />
                <div class="video-duration">{{ formatDuration(video.duration) }}</div>
              </div>
              <div class="video-info">
                <h4 class="video-title" :title="video.title">{{ video.title }}</h4>
                <div class="video-stats">
                  <span><el-icon><View /></el-icon> {{ formatNumber(video.viewCount) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="设置" name="settings">
          <el-card class="settings-card">
            <el-descriptions title="账户信息" :column="1" border>
              <el-descriptions-item label="用户名">{{ userStore.userInfo?.username }}</el-descriptions-item>
              <el-descriptions-item label="昵称">{{ userStore.userInfo?.nickname }}</el-descriptions-item>
              <el-descriptions-item label="邮箱">{{ userStore.userInfo?.email || '未设置' }}</el-descriptions-item>
            </el-descriptions>
            
            <div class="settings-actions">
              <el-button type="danger" @click="handleLogout">退出登录</el-button>
            </div>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('videos')
const defaultAvatar = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=default%20user%20avatar%20gray%20silhouette&image_size=square'

const myVideos = ref([])
const historyVideos = ref([])
const favoriteVideos = ref([])

const goToPlay = (id) => {
  router.push(`/play/${id}`)
}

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

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/home')
  }).catch(() => {})
}

const loadData = () => {
  const mockVideos = [
    {
      id: 1,
      title: '自制编程教学视频 - Vue3入门教程',
      coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=programming%20tutorial%20video%20thumbnail%20code%20on%20screen&image_size=landscape_16_9',
      duration: 1250,
      viewCount: 56800,
      danmakuCount: 1230
    },
    {
      id: 2,
      title: '我的生活Vlog - 周末出游',
      coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=vlog%20travel%20video%20thumbnail%20outdoor%20scenery&image_size=landscape_16_9',
      duration: 890,
      viewCount: 23500,
      danmakuCount: 560
    }
  ]
  
  myVideos.value = mockVideos
  
  historyVideos.value = [
    { ...mockVideos[0], progress: 45, watchedTime: 560 },
    { ...mockVideos[1], progress: 80, watchedTime: 712 }
  ]
  
  favoriteVideos.value = mockVideos
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-container {
  width: 100%;
}

.user-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 32px;
  margin-bottom: 24px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 24px;
}

.user-avatar {
  border: 4px solid rgba(255,255,255,0.3);
  box-shadow: 0 4px 20px rgba(0,0,0,0.2);
}

.user-info {
  color: #fff;
}

.user-name {
  font-size: 28px;
  font-weight: bold;
  margin: 0 0 8px;
}

.user-username {
  font-size: 14px;
  opacity: 0.8;
  margin: 0 0 8px;
}

.user-email {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  opacity: 0.8;
  margin: 0;
}

.user-stats {
  display: flex;
  gap: 48px;
  background: #fff;
  border-radius: 12px;
  padding: 24px 32px;
  margin-bottom: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #FB7299;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}

.user-tabs :deep(.el-tabs__item) {
  font-size: 15px;
}

.user-tabs :deep(.el-tabs__item.is-active) {
  color: #FB7299;
}

.user-tabs :deep(.el-tabs__active-bar) {
  background-color: #FB7299;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
  padding-top: 16px;
}

.video-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.video-card:hover {
  transform: translateY(-4px);
}

.video-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 16/9;
  border-radius: 8px;
  overflow: hidden;
  background: #f0f0f0;
}

.video-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-duration {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0,0,0,0.7);
  color: #fff;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
}

.video-progress {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: rgba(0,0,0,0.3);
}

.progress-bar {
  height: 100%;
  background: #FB7299;
}

.video-info {
  padding: 10px 2px 0;
}

.video-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin: 0 0 8px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.video-stats {
  display: flex;
  gap: 16px;
  color: #999;
  font-size: 12px;
}

.video-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.settings-card {
  margin-top: 16px;
}

.settings-actions {
  margin-top: 24px;
}
</style>
