<template>
  <div class="home-container">
    <div class="banner-section" v-if="bannerVideos.length > 0">
      <el-carousel :interval="4000" type="card" height="360px" indicator-position="outside">
        <el-carousel-item v-for="video in bannerVideos" :key="video.id">
          <div class="banner-item" @click="goToPlay(video.id)">
            <img :src="video.coverUrl" :alt="video.title" class="banner-image" />
            <div class="banner-overlay">
              <div class="banner-info">
                <h2 class="banner-title">{{ video.title }}</h2>
                <p class="banner-desc">{{ video.description }}</p>
                <div class="banner-stats">
                  <span><el-icon><View /></el-icon> {{ formatNumber(video.viewCount) }}播放</span>
                  <span><el-icon><Star /></el-icon> {{ formatNumber(video.likeCount) }}点赞</span>
                </div>
              </div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>
    
    <div class="section">
      <div class="section-header">
        <h3 class="section-title">
          <el-icon size="20" color="#FB7299"><Hot /></el-icon>
          热播推荐
        </h3>
        <router-link to="/video" class="more-link">查看更多 <el-icon><ArrowRight /></el-icon></router-link>
      </div>
      <div class="video-grid">
        <div 
          v-for="video in hotVideos" 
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
    </div>
    
    <div class="section">
      <div class="section-header">
        <h3 class="section-title">
          <el-icon size="20" color="#FB7299"><Star /></el-icon>
          为你推荐
        </h3>
      </div>
      <div class="video-grid">
        <div 
          v-for="video in recommendedVideos" 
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
    </div>
    
    <div class="section" v-for="category in categories" :key="category.id">
      <div class="section-header">
        <h3 class="section-title">
          <span class="category-icon">{{ category.icon }}</span>
          {{ category.name }}
        </h3>
      </div>
      <div class="video-grid">
        <div 
          v-for="video in getCategoryVideos(category.name)" 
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
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBannerVideos, getHotVideos, getRecommendedVideos } from '@/api/video'
import { getAllCategories } from '@/api/category'

const router = useRouter()

const bannerVideos = ref([])
const hotVideos = ref([])
const recommendedVideos = ref([])
const categories = ref([])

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

const getCategoryVideos = (categoryName) => {
  const allVideos = [...hotVideos.value, ...recommendedVideos.value]
  const shuffled = allVideos.sort(() => 0.5 - Math.random())
  return shuffled.slice(0, 6)
}

const loadData = async () => {
  try {
    const [banners, hots, recommended, cats] = await Promise.all([
      getBannerVideos().catch(() => []),
      getHotVideos().catch(() => []),
      getRecommendedVideos().catch(() => []),
      getAllCategories().catch(() => [])
    ])
    
    bannerVideos.value = banners.slice(0, 5)
    hotVideos.value = hots.slice(0, 6)
    recommendedVideos.value = recommended.slice(0, 12)
    categories.value = cats.filter((c) => c.type === 'video').slice(0, 4)
  } catch (error) {
    console.error('Failed to load data:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-container {
  width: 100%;
}

.banner-section {
  margin-bottom: 32px;
}

.banner-item {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
}

.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.banner-item:hover .banner-image {
  transform: scale(1.05);
}

.banner-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 40px 32px 24px;
  background: linear-gradient(transparent, rgba(0,0,0,0.8));
}

.banner-title {
  color: #fff;
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 12px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.banner-desc {
  color: rgba(255,255,255,0.85);
  font-size: 15px;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.banner-stats {
  display: flex;
  gap: 24px;
  color: rgba(255,255,255,0.8);
  font-size: 14px;
}

.banner-stats span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.section {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin: 0;
}

.category-icon {
  font-size: 20px;
}

.more-link {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #999;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.2s;
}

.more-link:hover {
  color: #FB7299;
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
</style>
