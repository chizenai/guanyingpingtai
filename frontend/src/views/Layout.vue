<template>
  <div class="layout-container">
    <header class="header">
      <div class="header-content">
        <div class="logo-section">
          <router-link to="/home" class="logo">
            <el-icon size="28" color="#FB7299"><VideoPlay /></el-icon>
            <span class="logo-text">哔哩哔哩</span>
          </router-link>
        </div>
        
        <nav class="nav-section">
          <router-link 
            v-for="item in navItems" 
            :key="item.path"
            :to="item.path" 
            class="nav-item"
            :class="{ active: isActive(item.path) }"
          >
            <el-icon :size="18"><component :is="item.icon" /></el-icon>
            <span>{{ item.name }}</span>
          </router-link>
        </nav>
        
        <div class="search-section">
          <div class="search-box">
            <el-input 
              v-model="searchKeyword" 
              placeholder="搜索视频、番剧..." 
              size="large"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
              <template #append>
                <el-button type="primary" @click="handleSearch">
                  <el-icon><Search /></el-icon>
                </el-button>
              </template>
            </el-input>
          </div>
        </div>
        
        <div class="user-section">
          <div v-if="userStore.isLoggedIn" class="user-info">
            <el-avatar :size="36" class="user-avatar">
              <img :src="userStore.userInfo?.avatar || defaultAvatar" alt="头像" />
            </el-avatar>
            <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            <el-dropdown @command="handleCommand">
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
              <template #dropdown>
                <el-dropdown-menu>
                  <router-link to="/user">
                    <el-dropdown-item command="profile">
                      <el-icon><User /></el-icon>
                      <span>个人中心</span>
                    </el-dropdown-item>
                  </router-link>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    <span>退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          <router-link v-else to="/login" class="login-btn">
            <el-button type="primary" size="small">登录/注册</el-button>
          </router-link>
          
          <el-tooltip content="上传视频" placement="bottom">
            <el-button class="upload-btn" type="primary" size="small" circle>
              <el-icon><Upload /></el-icon>
            </el-button>
          </el-tooltip>
          
          <el-tooltip content="消息" placement="bottom">
            <el-button class="icon-btn" text size="large">
              <el-badge :value="3" is-dot>
                <el-icon size="22"><Bell /></el-icon>
              </el-badge>
            </el-button>
          </el-tooltip>
        </div>
      </div>
    </header>
    
    <main class="main-content">
      <router-view />
    </main>
    
    <footer class="footer">
      <div class="footer-content">
        <div class="footer-links">
          <a href="#">关于我们</a>
          <span class="separator">|</span>
          <a href="#">联系我们</a>
          <span class="separator">|</span>
          <a href="#">帮助中心</a>
          <span class="separator">|</span>
          <a href="#">隐私政策</a>
          <span class="separator">|</span>
          <a href="#">用户协议</a>
        </div>
        <p class="copyright">© 2024 哔哩哔哩  (゜-゜)つロ 干杯~</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')

const defaultAvatar = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=default%20user%20avatar%20gray%20silhouette&image_size=square'

const navItems = [
  { name: '首页', path: '/home', icon: 'HomeFilled' },
  { name: '番剧', path: '/anime', icon: 'Reading' },
  { name: '视频', path: '/video', icon: 'VideoCamera' },
  { name: '长视频', path: '/movie', icon: 'Film' },
  { name: '直播', path: '/live', icon: 'Monitor' }
]

const isActive = (path) => {
  return route.path.startsWith(path)
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/search',
      query: { keyword: searchKeyword.value.trim() }
    })
    searchKeyword.value = ''
  } else {
    ElMessage.warning('请输入搜索关键词')
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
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
}
</script>

<style scoped>
.layout-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: #fff;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
  border-bottom: 1px solid #e4e4e4;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 64px;
  padding: 0 24px;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: #333;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
  background: linear-gradient(135deg, #FB7299 0%, #FF9A9E 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-section {
  display: flex;
  gap: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 6px;
  color: #666;
  text-decoration: none;
  font-size: 15px;
  transition: all 0.2s;
}

.nav-item:hover {
  background: #f5f5f5;
  color: #FB7299;
}

.nav-item.active {
  background: #FFF0F5;
  color: #FB7299;
  font-weight: 500;
}

.search-section {
  flex: 1;
  max-width: 500px;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: 20px;
  background: #f4f4f4;
  box-shadow: none;
}

.search-box :deep(.el-input__wrapper:hover) {
  background: #ebebeb;
}

.search-box :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  box-shadow: 0 0 0 2px rgba(251, 114, 153, 0.2);
}

.search-box :deep(.el-input-group__append) {
  background: transparent;
  border: none;
  padding: 0 4px;
}

.search-box :deep(.el-button) {
  border-radius: 50%;
  background: #FB7299;
  border: none;
}

.search-box :deep(.el-button:hover) {
  background: #FF9A9E;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #f5f5f5;
}

.username {
  font-size: 14px;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-icon {
  font-size: 12px;
  color: #999;
}

.icon-btn {
  color: #666;
}

.icon-btn:hover {
  color: #FB7299;
}

.upload-btn {
  background: linear-gradient(135deg, #FB7299 0%, #FF9A9E 100%);
  border: none;
}

.main-content {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 20px 24px;
}

.footer {
  background: #fff;
  border-top: 1px solid #e4e4e4;
  padding: 24px 0;
  margin-top: auto;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  text-align: center;
}

.footer-links {
  margin-bottom: 12px;
}

.footer-links a {
  color: #999;
  text-decoration: none;
  font-size: 13px;
  transition: color 0.2s;
}

.footer-links a:hover {
  color: #FB7299;
}

.separator {
  margin: 0 12px;
  color: #e4e4e4;
}

.copyright {
  color: #999;
  font-size: 13px;
  margin: 0;
}
</style>
