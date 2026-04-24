<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon size="24" color="#FB7299"><VideoCamera /></el-icon>
        视频
      </h1>
    </div>
    
    <div class="category-tabs">
      <el-tabs v-model="activeCategory" @tab-click="handleTabClick">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane 
          v-for="cat in videoCategories" 
          :key="cat.id" 
          :label="cat.name" 
          :name="cat.id.toString()" 
        />
      </el-tabs>
    </div>
    
    <div class="video-grid" v-loading="loading">
      <div 
        v-for="video in videos" 
        :key="video.id" 
        class="video-card"
        @click="goToPlay(video.id)"
      >
        <div class="video-cover">
          <img :src="video.coverUrl" :alt="video.title" />
          <div class="video-duration">{{ formatDuration(video.duration) }}</div>
          <div class="video-overlay">
            <el-icon size="48"><VideoPlay /></el-icon>
          </div>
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
    
    <div class="pagination-section" v-if="total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>
    
    <el-empty v-if="!loading && videos.length === 0" description="暂无视频" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getVideosByType } from '@/api/video'
import { getCategoriesByType } from '@/api/category'

const router = useRouter()

const loading = ref(false)
const activeCategory = ref('all')
const videoCategories = ref([])
const videos = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)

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

const loadCategories = async () => {
  try {
    videoCategories.value = await getCategoriesByType('video')
  } catch (error) {
    console.error('Failed to load categories:', error)
  }
}

const loadVideos = async () => {
  loading.value = true
  try {
    const result = await getVideosByType('video', {
      page: currentPage.value - 1,
      size: pageSize.value
    })
    videos.value = result.content || result || []
    total.value = result.totalElements || videos.value.length
  } catch (error) {
    console.error('Failed to load videos:', error)
    videos.value = []
  } finally {
    loading.value = false
  }
}

const handleTabClick = () => {
  currentPage.value = 1
  loadVideos()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadVideos()
}

onMounted(() => {
  loadCategories()
  loadVideos()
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

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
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
  transition: transform 0.3s;
}

.video-card:hover .video-cover img {
  transform: scale(1.05);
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

.video-overlay {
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

.video-card:hover .video-overlay {
  opacity: 1;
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
  transition: color 0.2s;
}

.video-card:hover .video-title {
  color: #FB7299;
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

.pagination-section {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}
</style>
