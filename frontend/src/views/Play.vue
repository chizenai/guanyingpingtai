<template>
  <div class="play-container">
    <div class="video-section">
      <div class="video-player-wrapper">
        <div ref="playerContainer" class="video-player"></div>
        
        <div class="danmaku-send" v-if="isLoggedIn">
          <el-input
            v-model="danmakuInput"
            placeholder="发个友善的弹幕吧~"
            size="large"
            @keyup.enter="sendDanmaku"
            class="danmaku-input"
          >
            <template #prefix>
              <el-select v-model="danmakuColor" size="small" style="width: 80px;">
                <el-option label="白色" value="#ffffff" />
                <el-option label="红色" value="#ff0000" />
                <el-option label="绿色" value="#00ff00" />
                <el-option label="蓝色" value="#0000ff" />
                <el-option label="黄色" value="#ffff00" />
              </el-select>
            </template>
            <template #suffix>
              <el-button type="primary" size="large" @click="sendDanmaku">发送</el-button>
            </template>
          </el-input>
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
            <el-button 
              :type="actions.isLiked ? 'primary' : 'default'"
              size="small" 
              class="action-btn"
              @click="handleLike"
            >
              <el-icon><GoodFilled /></el-icon>
              点赞 ({{ formatNumber(video?.likeCount || 0) }})
            </el-button>
            <el-button 
              :type="actions.isCoined ? 'primary' : 'default'"
              size="small" 
              class="action-btn"
              @click="handleCoin"
            >
              <el-icon><Star /></el-icon>
              投币
            </el-button>
            <el-button 
              :type="actions.isFavorited ? 'primary' : 'default'"
              size="small" 
              class="action-btn"
              @click="handleFavorite"
            >
              <el-icon><Collection /></el-icon>
              收藏
            </el-button>
            <el-button 
              :type="actions.isFollowed ? 'primary' : 'default'"
              size="small" 
              class="action-btn"
              @click="handleFollow"
            >
              <el-icon><Plus v-if="!actions.isFollowed" /><Check v-else /></el-icon>
              {{ actions.isFollowed ? '已关注' : '关注' }}
            </el-button>
          </div>
        </div>
        
        <div class="uploader-info">
          <el-avatar :size="56" class="uploader-avatar">
            <img :src="uploaderAvatar" alt="UP主头像" />
          </el-avatar>
          <div class="uploader-detail">
            <div class="uploader-name">
              {{ video?.uploader?.nickname || video?.uploader?.username || 'UP主' }}
            </div>
            <div class="uploader-stats">
              <span>{{ formatNumber(uploaderStats.followerCount || 0) }}粉丝</span>
              <span>{{ formatNumber(uploaderStats.followingCount || 0) }}关注</span>
            </div>
          </div>
          <el-button 
            :type="actions.isFollowed ? '' : 'primary'"
            size="small" 
            class="follow-btn"
            @click="handleFollow"
          >
            {{ actions.isFollowed ? '已关注' : '+ 关注' }}
          </el-button>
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
      
      <div class="comment-section">
        <div class="comment-header">
          <span class="comment-title">评论 ({{ commentTotal }})</span>
        </div>
        
        <div class="comment-input-area" v-if="isLoggedIn">
          <el-avatar :size="40" class="comment-user-avatar">
            <img :src="currentUserAvatar" alt="用户头像" />
          </el-avatar>
          <div class="comment-input-wrapper">
            <el-input
              v-model="commentInput"
              type="textarea"
              :rows="3"
              placeholder="说点什么吧~"
              maxlength="1000"
              show-word-limit
              class="comment-textarea"
            />
            <div class="comment-actions">
              <el-button type="primary" size="small" @click="submitComment">发布评论</el-button>
            </div>
          </div>
        </div>
        
        <div class="comment-list">
          <div 
            v-for="comment in comments" 
            :key="comment.id" 
            class="comment-item"
          >
            <el-avatar :size="48" class="comment-avatar">
              <img :src="comment.user?.avatar" alt="用户头像" />
            </el-avatar>
            <div class="comment-content">
              <div class="comment-info">
                <span class="comment-username">{{ comment.user?.nickname || comment.user?.username }}</span>
                <span class="comment-time">{{ comment.createdAt }}</span>
              </div>
              <div class="comment-text">{{ comment.content }}</div>
              <div class="comment-actions">
                <span 
                  class="action-item" 
                  :class="{ 'liked': comment.isLiked }"
                  @click="toggleCommentLike(comment)"
                >
                  <el-icon><ThumbUp /></el-icon>
                  {{ comment.likeCount || 0 }}
                </span>
                <span class="action-item" @click="startReply(comment)">
                  <el-icon><ChatDotRound /></el-icon>
                  回复
                </span>
                <span v-if="comment.hasReplies" class="action-item" @click="toggleReplies(comment)">
                  <el-icon><ArrowDown v-if="!comment.showReplies" /><ArrowUp v-else /></el-icon>
                  展开回复 ({{ comment.replyCount }})
                </span>
              </div>
              
              <div v-if="comment.showReplies" class="reply-list">
                <div 
                  v-for="reply in comment.replies" 
                  :key="reply.id" 
                  class="reply-item"
                >
                  <el-avatar :size="32" class="reply-avatar">
                    <img :src="reply.user?.avatar" alt="用户头像" />
                  </el-avatar>
                  <div class="reply-content">
                    <span class="reply-username">{{ reply.user?.nickname || reply.user?.username }}</span>
                    <span v-if="reply.replyTo" class="reply-to"> 回复 </span>
                    <span v-if="reply.replyTo" class="reply-to-user">{{ reply.replyTo?.nickname }}</span>
                    <span class="reply-text">: {{ reply.content }}</span>
                    <div class="reply-actions">
                      <span 
                        class="action-item" 
                        :class="{ 'liked': reply.isLiked }"
                        @click="toggleCommentLike(reply)"
                      >
                        <el-icon><ThumbUp /></el-icon>
                        {{ reply.likeCount || 0 }}
                      </span>
                      <span class="action-item" @click="startReply(reply, comment)">
                        回复
                      </span>
                    </div>
                  </div>
                </div>
              </div>
              
              <div v-if="replyingTo === comment" class="reply-input">
                <el-input
                  v-model="replyInput"
                  placeholder="回复评论"
                  size="small"
                  @keyup.enter="submitReply(comment)"
                >
                  <template #suffix>
                    <el-button type="primary" size="small" @click="submitReply(comment)">发送</el-button>
                  </template>
                </el-input>
              </div>
            </div>
          </div>
        </div>
        
        <div class="load-more" v-if="hasMoreComments">
          <el-button text @click="loadMoreComments">加载更多</el-button>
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
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import Player from 'xgplayer'
import HlsPlugin from 'xgplayer-hls'
import DanmuPlugin from 'xgplayer/es/plugins/danmu'
import 'xgplayer/es/plugins/danmu/index.css'
import { useUserStore } from '@/stores/user'
import { 
  getVideoById, 
  getRecommendedVideos,
  getVideoActions,
  toggleLike,
  giveCoin,
  toggleFavorite,
  getVideoQualities,
  getVideoProgress,
  saveVideoProgress,
  getDanmakus,
  sendDanmaku as sendDanmakuApi
} from '@/api/video'
import { getComments, getReplies, createComment, toggleCommentLike as toggleCommentLikeApi } from '@/api/comment'
import { toggleFollow, getUserStats } from '@/api/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const playerContainer = ref(null)
let player = null
let progressTimer = null

const video = ref(null)
const recommendVideos = ref([])
const showDesc = ref(false)
const isLoggedIn = computed(() => userStore.isLoggedIn)

const currentUserAvatar = computed(() => {
  return userStore.userInfo?.avatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=default%20user%20avatar&image_size=square'
})

const uploaderAvatar = ref('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cartoon%20avatar%20cute%20anime%20style&image_size=square')

const actions = ref({
  isLiked: false,
  isCoined: false,
  isFavorited: false,
  isFollowed: false
})

const uploaderStats = ref({
  followerCount: 0,
  followingCount: 0
})

const videoQualities = ref([])
const currentQuality = ref('720p')

const danmakuInput = ref('')
const danmakuColor = ref('#ffffff')
const danmakuList = ref([])

const comments = ref([])
const commentInput = ref('')
const commentPage = ref(0)
const commentTotal = ref(0)
const hasMoreComments = ref(true)
const replyingTo = ref(null)
const replyInput = ref('')
const replyingToParent = ref(null)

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
  if (player) {
    player.destroy()
    player = null
  }
  loadVideoData()
}

const initPlayer = async () => {
  if (!playerContainer.value || !video.value) return
  
  await nextTick()
  
  const sampleVideoUrl = 'https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/720/Big_Buck_Bunny_720_10s_1MB.mp4'
  
  const danmuComments = danmakuList.value.map(d => ({
    duration: 15000,
    id: d.id.toString(),
    start: Math.floor(d.time * 1000),
    txt: d.content,
    mode: d.type || 'scroll',
    style: {
      color: d.color || '#ffffff',
      fontSize: `${d.fontSize || 25}px`
    }
  }))
  
  const config = {
    id: 'xgplayer',
    url: video.value.videoUrl || sampleVideoUrl,
    width: '100%',
    height: '100%',
    autoplay: false,
    fluid: true,
    fitVideoSize: 'fixWidth',
    screenShot: true,
    pip: true,
    download: true,
    playNext: false,
    shortCuts: {
      open: true,
      list: ['onDoubleFullscreen', 'playPause', 'volume']
    },
    controls: true,
    marginControls: true,
    textTrack: [],
    plugins: [DanmuPlugin],
    danmu: {
      comments: danmuComments,
      defaultOpen: true,
      area: { start: 0, end: 0.8 },
      channelSize: 24,
      fontSize: 25,
      opacity: 1
    },
    defaultPlaybackRate: 1,
    playbackRate: [0.5, 0.75, 1, 1.25, 1.5, 2],
    defaultQuality: 1,
    quality: [
      {
        name: '480P',
        url: video.value.videoUrl || sampleVideoUrl
      },
      {
        name: '720P',
        url: video.value.videoUrl || sampleVideoUrl
      },
      {
        name: '1080P',
        url: video.value.videoUrl || sampleVideoUrl
      }
    ]
  }
  
  try {
    player = new Player(config)
    
    player.on('play', () => {
      startProgressTracking()
    })
    
    player.on('pause', () => {
      stopProgressTracking()
      saveCurrentProgress()
    })
    
    player.on('ended', () => {
      stopProgressTracking()
      if (isLoggedIn.value) {
        saveVideoProgress(video.value.id, 1.0, player.duration)
      }
    })
    
    player.on('timeupdate', () => {
    })
    
    player.on('error', (err) => {
      console.error('Player error:', err)
    })
    
    if (isLoggedIn.value) {
      loadSavedProgress()
    }
    
    loadDanmakus()
    
  } catch (error) {
    console.error('Failed to init player:', error)
  }
}

const startProgressTracking = () => {
  if (progressTimer) clearInterval(progressTimer)
  progressTimer = setInterval(() => {
    if (player && isLoggedIn.value && player.currentTime > 0) {
      saveCurrentProgress()
    }
  }, 5000)
}

const stopProgressTracking = () => {
  if (progressTimer) {
    clearInterval(progressTimer)
    progressTimer = null
  }
}

const saveCurrentProgress = () => {
  if (!player || !video.value || !isLoggedIn.value) return
  const progress = player.currentTime / player.duration
  if (progress > 0.01) {
    saveVideoProgress(video.value.id, progress, player.duration)
  }
}

const loadSavedProgress = async () => {
  if (!video.value) return
  try {
    const progress = await getVideoProgress(video.value.id)
    if (progress && progress.progress > 0 && progress.progress < 0.9) {
      nextTick(() => {
        if (player) {
          const seekTime = progress.progress * (progress.duration || player.duration)
          player.seek(seekTime)
        }
      })
    }
  } catch (error) {
    console.log('No saved progress found')
  }
}

const loadDanmakus = async () => {
  if (!video.value) return
  try {
    const danmakus = await getDanmakus(video.value.id)
    danmakuList.value = danmakus
    
    if (player && danmakus.length > 0) {
      const danmuPlugin = player.getPlugin('danmu')
      if (danmuPlugin) {
        const comments = danmakus.map(d => ({
          duration: 15000,
          id: d.id.toString(),
          start: Math.floor(d.time * 1000),
          txt: d.content,
          mode: d.type || 'scroll',
          style: {
            color: d.color || '#ffffff',
            fontSize: `${d.fontSize || 25}px`
          }
        }))
        danmuPlugin.updateComments(comments, true)
      }
    }
  } catch (error) {
    console.error('Failed to load danmakus:', error)
  }
}

const sendDanmaku = async () => {
  if (!danmakuInput.value.trim() || !video.value || !isLoggedIn.value) return
  
  try {
    const currentTime = player ? player.currentTime : 0
    await sendDanmakuApi({
      videoId: video.value.id,
      time: currentTime,
      content: danmakuInput.value.trim(),
      color: danmakuColor.value,
      type: 'scroll',
      fontSize: 25
    })
    
    if (player) {
      const danmuPlugin = player.getPlugin('danmu')
      if (danmuPlugin) {
        danmuPlugin.sendComment({
          duration: 15000,
          id: Date.now().toString(),
          start: Math.floor(currentTime * 1000),
          txt: danmakuInput.value.trim(),
          mode: 'scroll',
          style: {
            color: danmakuColor.value,
            fontSize: '25px'
          }
        })
      }
    }
    
    danmakuInput.value = ''
    ElMessage.success('弹幕发送成功')
    
  } catch (error) {
    ElMessage.error('弹幕发送失败: ' + error.message)
  }
}

const loadVideoData = async () => {
  const videoId = route.params.id
  if (!videoId) return
  
  try {
    video.value = await getVideoById(parseInt(videoId))
    if (video.value?.uploader?.avatar) {
      uploaderAvatar.value = video.value.uploader.avatar
    }
    
    try {
      const actionData = await getVideoActions(parseInt(videoId))
      actions.value = {
        isLiked: actionData.isLiked,
        isCoined: actionData.isCoined,
        isFavorited: actionData.isFavorited,
        isFollowed: false
      }
    } catch (e) {
      console.log('No action data')
    }
    
    if (video.value?.uploader) {
      try {
        const stats = await getUserStats(video.value.uploader.id)
        uploaderStats.value = stats
        actions.value.isFollowed = stats.isFollowed
      } catch (e) {
        console.log('No uploader stats')
      }
    }
    
    nextTick(() => {
      initPlayer()
    })
    
  } catch (error) {
    console.error('Failed to load video:', error)
  }
}

const loadRecommendVideos = async () => {
  try {
    const result = await getRecommendedVideos()
    recommendVideos.value = result.slice(0, 10)
  } catch (error) {
    console.error('Failed to load recommend videos:', error)
    generateMockRecommendVideos()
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
  
  recommendVideos.value = titles.map((title, index) => ({
    id: index + 200,
    title,
    coverUrl: `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(title)}&image_size=landscape_16_9`,
    duration: Math.floor(Math.random() * 3600) + 60,
    viewCount: Math.floor(Math.random() * 500000) + 1000
  }))
}

const loadComments = async () => {
  if (!video.value) return
  
  try {
    const result = await getComments(video.value.id, { page: 0, size: 20 })
    comments.value = result.content || result
    commentTotal.value = result.totalElements || result.length
    hasMoreComments.value = result.content ? result.content.length >= 20 : false
  } catch (error) {
    console.error('Failed to load comments:', error)
    generateMockComments()
  }
}

const generateMockComments = () => {
  comments.value = [
    {
      id: 1,
      user: {
        id: 1,
        nickname: '热心网友小王',
        avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cartoon%20avatar%20boy%20blue&image_size=square'
      },
      content: '这个视频太棒了！UP主加油！',
      likeCount: 128,
      isLiked: false,
      hasReplies: true,
      replyCount: 3,
      showReplies: false,
      createdAt: '2024-01-15 12:30:00',
      replies: [
        {
          id: 11,
          user: {
            id: 2,
            nickname: '路过的路人甲',
            avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cartoon%20avatar%20girl%20pink&image_size=square'
          },
          content: '同意！说得太对了！',
          likeCount: 15,
          isLiked: false,
          createdAt: '2024-01-15 13:00:00'
        }
      ]
    },
    {
      id: 2,
      user: {
        id: 3,
        nickname: '技术爱好者',
        avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cartoon%20avatar%20tech%20style&image_size=square'
      },
      content: '学到了很多，UP主讲得很清楚，下次还会来看！',
      likeCount: 56,
      isLiked: false,
      hasReplies: false,
      replyCount: 0,
      showReplies: false,
      createdAt: '2024-01-14 18:20:00',
      replies: []
    }
  ]
  commentTotal.value = 2
}

const loadMoreComments = async () => {
  commentPage.value++
  try {
    const result = await getComments(video.value.id, { page: commentPage.value, size: 20 })
    if (result.content && result.content.length > 0) {
      comments.value = [...comments.value, ...result.content]
      hasMoreComments.value = result.content.length >= 20
    } else {
      hasMoreComments.value = false
    }
  } catch (error) {
    hasMoreComments.value = false
  }
}

const submitComment = async () => {
  if (!commentInput.value.trim() || !video.value) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  try {
    await createComment({
      videoId: video.value.id,
      content: commentInput.value.trim()
    })
    commentInput.value = ''
    ElMessage.success('评论发布成功')
    commentPage.value = 0
    loadComments()
  } catch (error) {
    ElMessage.error('评论发布失败: ' + error.message)
  }
}

const startReply = (comment, parentComment = null) => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  replyingTo.value = comment
  replyingToParent.value = parentComment || comment
  nextTick(() => {
    replyInput.value = ''
  })
}

const submitReply = async (parentComment) => {
  if (!replyInput.value.trim() || !video.value) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  try {
    await createComment({
      videoId: video.value.id,
      content: replyInput.value.trim(),
      parentId: replyingToParent.value?.id,
      replyToId: replyingTo.value?.user?.id
    })
    
    replyInput.value = ''
    replyingTo.value = null
    replyingToParent.value = null
    ElMessage.success('回复成功')
    
    loadComments()
  } catch (error) {
    ElMessage.error('回复失败: ' + error.message)
  }
}

const toggleReplies = (comment) => {
  comment.showReplies = !comment.showReplies
}

const toggleCommentLike = async (comment) => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    const result = await toggleCommentLikeApi(comment.id)
    comment.isLiked = result.isLiked
    comment.likeCount = result.isLiked ? (comment.likeCount || 0) + 1 : Math.max(0, (comment.likeCount || 0) - 1)
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleLike = async () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  if (!video.value) return
  
  try {
    const result = await toggleLike(video.value.id)
    actions.value.isLiked = result.isLiked
    if (video.value) {
      video.value.likeCount = result.isLiked 
        ? (video.value.likeCount || 0) + 1 
        : Math.max(0, (video.value.likeCount || 0) - 1)
    }
    ElMessage.success(result.isLiked ? '点赞成功' : '取消点赞')
  } catch (error) {
    ElMessage.error('操作失败: ' + error.message)
  }
}

const handleCoin = async () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  if (!video.value) return
  
  if (actions.value.isCoined) {
    ElMessage.warning('您已经投过币了')
    return
  }
  
  try {
    await giveCoin(video.value.id, 1)
    actions.value.isCoined = true
    ElMessage.success('投币成功')
  } catch (error) {
    ElMessage.error('投币失败: ' + error.message)
  }
}

const handleFavorite = async () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  if (!video.value) return
  
  try {
    const result = await toggleFavorite(video.value.id)
    actions.value.isFavorited = result.isFavorited
    ElMessage.success(result.isFavorited ? '收藏成功' : '取消收藏')
  } catch (error) {
    ElMessage.error('操作失败: ' + error.message)
  }
}

const handleFollow = async () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  if (!video.value?.uploader) return
  
  try {
    const result = await toggleFollow(video.value.uploader.id)
    actions.value.isFollowed = result.isFollowing
    if (actions.value.isFollowed) {
      uploaderStats.value.followerCount = (uploaderStats.value.followerCount || 0) + 1
    } else {
      uploaderStats.value.followerCount = Math.max(0, (uploaderStats.value.followerCount || 0) - 1)
    }
    ElMessage.success(result.isFollowing ? '关注成功' : '取消关注')
  } catch (error) {
    ElMessage.error('操作失败: ' + error.message)
  }
}

onMounted(() => {
  userStore.initUser()
  loadVideoData()
  loadRecommendVideos()
  loadComments()
})

onUnmounted(() => {
  stopProgressTracking()
  if (player) {
    player.destroy()
    player = null
  }
})
</script>

<style scoped>
@import 'xgplayer/dist/index.min.css';

.play-container {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
  width: 100%;
}

.video-section {
  min-width: 0;
}

.video-player-wrapper {
  width: 100%;
  aspect-ratio: 16/9;
  background: #000;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}

.video-player {
  width: 100%;
  height: 100%;
}

:deep(.xgplayer) {
  width: 100% !important;
  height: 100% !important;
}

.danmaku-send {
  position: absolute;
  bottom: 60px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  z-index: 100;
}

.danmaku-input :deep(.el-input__wrapper) {
  background: rgba(0, 0, 0, 0.7);
  border: none;
  box-shadow: none;
}

.danmaku-input :deep(.el-input__inner) {
  color: #fff;
}

.danmaku-input :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.6);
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
  display: flex;
  gap: 16px;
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

.comment-section {
  margin-top: 24px;
  background: #fff;
  border-radius: 12px;
  padding: 20px;
}

.comment-header {
  margin-bottom: 16px;
}

.comment-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.comment-input-area {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f0f0;
}

.comment-input-wrapper {
  flex: 1;
}

.comment-textarea {
  margin-bottom: 12px;
}

.comment-actions {
  display: flex;
  justify-content: flex-end;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 12px;
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
  min-width: 0;
}

.comment-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-username {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-text {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  margin-bottom: 8px;
}

.comment-actions {
  display: flex;
  gap: 16px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #999;
  cursor: pointer;
  transition: color 0.2s;
}

.action-item:hover {
  color: #666;
}

.action-item.liked {
  color: #FB7299;
}

.reply-list {
  margin-top: 12px;
  padding-left: 12px;
  border-left: 2px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.reply-item {
  display: flex;
  gap: 10px;
}

.reply-avatar {
  flex-shrink: 0;
}

.reply-content {
  flex: 1;
  min-width: 0;
  font-size: 13px;
}

.reply-username {
  font-weight: 500;
  color: #333;
}

.reply-to {
  color: #999;
}

.reply-to-user {
  font-weight: 500;
  color: #FB7299;
}

.reply-text {
  color: #333;
  line-height: 1.6;
}

.reply-actions {
  margin-top: 6px;
  display: flex;
  gap: 12px;
}

.reply-input {
  margin-top: 12px;
}

.load-more {
  text-align: center;
  margin-top: 20px;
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
