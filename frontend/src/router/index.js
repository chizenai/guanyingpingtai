import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录 - 哔哩哔哩' }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页 - 哔哩哔哩' }
      },
      {
        path: 'anime',
        name: 'Anime',
        component: () => import('@/views/Anime.vue'),
        meta: { title: '番剧 - 哔哩哔哩' }
      },
      {
        path: 'video',
        name: 'Video',
        component: () => import('@/views/Video.vue'),
        meta: { title: '视频 - 哔哩哔哩' }
      },
      {
        path: 'movie',
        name: 'Movie',
        component: () => import('@/views/Movie.vue'),
        meta: { title: '长视频 - 哔哩哔哩' }
      },
      {
        path: 'live',
        name: 'Live',
        component: () => import('@/views/Live.vue'),
        meta: { title: '直播 - 哔哩哔哩' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/User.vue'),
        meta: { title: '我的 - 哔哩哔哩', requiresAuth: true }
      },
      {
        path: 'search',
        name: 'Search',
        component: () => import('@/views/Search.vue'),
        meta: { title: '搜索 - 哔哩哔哩' }
      },
      {
        path: 'play/:id',
        name: 'Play',
        component: () => import('@/views/Play.vue'),
        meta: { title: '播放视频 - 哔哩哔哩' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '哔哩哔哩'
  
  const userStore = useUserStore()
  userStore.initUser()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else {
    next()
  }
})

export default router
