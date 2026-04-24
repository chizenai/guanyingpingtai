<template>
  <div class="search-container">
    <div class="search-header">
      <h1 class="page-title">
        <el-icon size="24" color="#FB7299"><Search /></el-icon>
        搜索结果
        <span class="search-keyword">"{{ keyword }}"</span>
      </h1>
      
      <div class="search-filters">
        <el-radio-group v-model="searchType" @change="handleTypeChange">
          <el-radio-button label="all">全部</el-radio-button>
          <el-radio-button label="video">视频</el-radio-button>
          <el-radio-button label="anime">番剧</el-radio-button>
          <el-radio-button label="movie">长视频</el-radio-button>
        </el-radio-group>
        
        <el-select v-model="sortBy" @change="handleSortChange" placeholder="排序" style="width: 120px">
          <el-option label="综合排序" value="default" />
          <el-option label="最多播放" value="view" />
          <el-option label="最新发布" value="new" />
        </el-select>
      </div>
    </div>
    
    <div class="search-results" v-loading="loading">
      <div class="result-count" v-if="total > 0">
        找到 <span class="highlight">{{ total }}</span> 个相关视频
      </div>
      
      <div class="video-grid">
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
            <p class="video-desc" :title="video.description">{{ video.description }}</p>
            <div class="video-stats">
              <span><el-icon><View /></el-icon> {{ formatNumber(video.viewCount) }}播放</span>
              <span><el-icon><ChatDotRound /></el-icon> {{ formatNumber(video.danmakuCount) }}弹幕</span>
              <span><el-icon><Star /></el-icon> {{ formatNumber(video.likeCount) }}点赞</span>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && videos.length === 0" description="没有找到相关视频">
        <template #description>
          <span>没有找到与 "{{ keyword }}" 相关的视频</span>
        </template>
        <el-button type="primary" @click="goToHome">去首页看看</el-button>
      </el-empty>
    </div>
    
    <div class="pagination-section" v-if="total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next, jumper"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { searchVideos, getRecommendedVideos } from '@/api/video'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const searchType = ref('all')
const sortBy = ref('default')
const videos = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)

const keyword = computed(() => route.query.keyword || '')

const goToPlay = (id) => {
  router.push(`/play/${id}`)
}

const goToHome = () => {
  router.push('/home')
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

const loadSearchResults = async () => {
  if (!keyword.value) {
    videos.value = []
    total.value = 0
    return
  }
  
  loading.value = true
  try {
    const result = await searchVideos(keyword.value, {
      page: currentPage.value - 1,
      size: pageSize.value
    })
    videos.value = result.content || result || []
    total.value = result.totalElements || videos.value.length
  } catch (error) {
    console.error('Search failed:', error)
    const recommended = await getRecommendedVideos().catch(() => [])
    videos.value = recommended.slice(0, 6)
    total.value = videos.value.length
  } finally {
    loading.value = false
  }
}

const handleTypeChange = () => {
  currentPage.value = 1
  loadSearchResults()
}

const handleSortChange = () => {
  currentPage.value = 1
  loadSearchResults()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadSearchResults()
}

watch(
  () => route.query.keyword,
  () => {
    currentPage.value = 1
    loadSearchResults()
  }
)

onMounted(() => {
  loadSearchResults()
})
</script>

<style scoped>
.search-container {
  width: 100%;
}

.search-header {
  margin-bottom: 24px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin: 0 0 16px;
}

.search-keyword {
  color: #FB7299;
}

.search-filters {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  padding: 16px;
  border-radius: 8px;
}

.search-results {
  width: 100%;
}

.result-count {
  font-size: 14px;
  color: #999;
  margin-bottom: 20px;
}

.highlight {
  color: #FB7299;
  font-weight: bold;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 24px;
}

.video-card {
  display: flex;
  gap: 16px;
  background: #fff;
  border-radius: 12px;
  padding: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.video-card:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.video-cover {
  position: relative;
  width: 200px;
  min-width: 200px;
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
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.video-title {
  font-size: 16px;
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

.video-desc {
  font-size: 13px;
  color: #999;
  margin: 0 0 12px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.video-stats {
  display: flex;
  gap: 20px;
  color: #999;
  font-size: 13px;
  margin-top: auto;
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
