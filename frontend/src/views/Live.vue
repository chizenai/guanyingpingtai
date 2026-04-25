<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon size="24" color="#FB7299"><Monitor /></el-icon>
        直播
      </h1>
    </div>
    
    <div class="live-banner">
      <div class="banner-content">
        <div class="live-tag">
          <el-icon><VideoPlay /></el-icon>
          热门直播中
        </div>
        <h2 class="banner-title">发现精彩直播内容</h2>
        <p class="banner-desc">游戏、娱乐、音乐、户外，应有尽有</p>
      </div>
    </div>
    
    <div class="category-tabs">
      <el-tabs v-model="activeCategory" @tab-click="handleTabClick">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane 
          v-for="cat in liveCategories" 
          :key="cat.id" 
          :label="cat.name" 
          :name="cat.id.toString()" 
        />
      </el-tabs>
    </div>
    
    <div class="live-grid" v-loading="loading">
      <div 
        v-for="(item, index) in liveList" 
        :key="index" 
        class="live-card"
        @click="goToPlay(item.id)"
      >
        <div class="live-cover">
          <img :src="item.coverUrl" :alt="item.title" />
          <div class="live-status">
            <span class="status-dot"></span>
            直播中
          </div>
          <div class="live-viewers">
            <el-icon><User /></el-icon>
            {{ formatNumber(item.viewCount) }} 人气
          </div>
          <div class="live-overlay">
            <el-icon size="48"><VideoPlay /></el-icon>
          </div>
        </div>
        <div class="live-info">
          <h4 class="live-title" :title="item.title">{{ item.title }}</h4>
          <div class="live-anchor">
            <el-avatar :size="24" class="anchor-avatar">
              <img :src="item.anchorAvatar" />
            </el-avatar>
            <span class="anchor-name">{{ item.anchorName }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <el-empty v-if="!loading && liveList.length === 0" description="暂无直播" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getVideosByType, getVideosByCategory } from '@/api/video'
import { getCategoriesByType } from '@/api/category'

const router = useRouter()

const loading = ref(false)
const activeCategory = ref('all')
const liveCategories = ref([])
const liveList = ref([])

const goToPlay = (id) => {
  router.push(`/play/${id}`)
}

const formatNumber = (num) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toString()
}

const loadCategories = async () => {
  try {
    liveCategories.value = await getCategoriesByType('live')
  } catch (error) {
    console.error('Failed to load categories:', error)
  }
}

const loadLiveStreams = async (categoryId = activeCategory.value) => {
  loading.value = true
  try {
    let result
    if (categoryId === 'all') {
      result = await getVideosByType('live', {
        page: 0,
        size: 12
      })
    } else {
      result = await getVideosByCategory(parseInt(categoryId), {
        page: 0,
        size: 12
      })
    }
    const videos = result.content || result || []
    
    liveList.value = videos.map((v) => ({
      ...v,
      anchorName: v.uploader?.nickname || '主播',
      anchorAvatar: v.uploader?.avatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=streamer%20avatar%20cartoon%20style&image_size=square'
    }))
  } catch (error) {
    console.error('Failed to load live streams:', error)
    liveList.value = generateMockLiveStreams()
  } finally {
    loading.value = false
  }
}

const generateMockLiveStreams = () => {
  const mockTitles = [
    '【游戏】原神4.0新地图探索',
    '【娱乐】和大家聊聊天~',
    '【音乐】经典老歌翻唱',
    '【户外】城市夜景骑行',
    '【游戏】英雄联盟冲分中',
    '【娱乐】今天吃什么？',
    '【音乐】钢琴演奏会',
    '【户外】公园散步直播'
  ]
  
  return mockTitles.map((title, index) => ({
    id: index + 100,
    title,
    coverUrl: `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(title)}%20live%20stream%20thumbnail&image_size=landscape_16_9`,
    viewCount: Math.floor(Math.random() * 50000) + 1000,
    anchorName: ['小主播', '大明星', '游戏达人', '音乐才女', '户外探险家'][index % 5],
    anchorAvatar: `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cute%20avatar%20cartoon%20style%20${index}&image_size=square`
  }))
}

const handleTabClick = (tab) => {
  loadLiveStreams(tab.paneName)
}

onMounted(() => {
  loadCategories()
  loadLiveStreams()
})
</script>

<style scoped>
.page-container {
  width: 100%;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin: 0;
}

.live-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
}

.live-banner::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: radial-gradient(at 10% 20%, rgba(255,255,255,0.1) 0px, transparent 50%),
                      radial-gradient(at 90% 80%, rgba(255,255,255,0.1) 0px, transparent 50%);
}

.banner-content {
  position: relative;
  z-index: 1;
}

.live-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: rgba(255,255,255,0.2);
  color: #fff;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 14px;
  margin-bottom: 16px;
}

.banner-title {
  font-size: 32px;
  font-weight: bold;
  color: #fff;
  margin: 0 0 12px;
}

.banner-desc {
  font-size: 16px;
  color: rgba(255,255,255,0.85);
  margin: 0;
}

.category-tabs {
  margin-bottom: 24px;
  background: #fff;
  padding: 0 16px;
  border-radius: 8px;
}

.category-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  padding: 0 24px;
}

.category-tabs :deep(.el-tabs__item.is-active) {
  color: #FB7299;
}

.category-tabs :deep(.el-tabs__active-bar) {
  background-color: #FB7299;
}

.live-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.live-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.live-card:hover {
  transform: translateY(-4px);
}

.live-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 16/9;
  border-radius: 8px;
  overflow: hidden;
  background: #f0f0f0;
}

.live-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.live-card:hover .live-cover img {
  transform: scale(1.05);
}

.live-status {
  position: absolute;
  top: 8px;
  left: 8px;
  display: flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%);
  color: #fff;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 4px;
}

.status-dot {
  width: 6px;
  height: 6px;
  background: #fff;
  border-radius: 50%;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.live-viewers {
  position: absolute;
  bottom: 8px;
  left: 8px;
  display: flex;
  align-items: center;
  gap: 4px;
  background: rgba(0,0,0,0.7);
  color: #fff;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 4px;
}

.live-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.2s;
}

.live-card:hover .live-overlay {
  opacity: 1;
}

.live-info {
  padding: 10px 2px 0;
}

.live-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin: 0 0 8px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.2s;
}

.live-card:hover .live-title {
  color: #FB7299;
}

.live-anchor {
  display: flex;
  align-items: center;
  gap: 8px;
}

.anchor-avatar {
  border: 2px solid #FB7299;
}

.anchor-name {
  font-size: 13px;
  color: #999;
}
</style>
