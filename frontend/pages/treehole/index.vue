<template>
  <view class="treehole-container">
    <view class="tab-bar">
      <view :class="['tab-item', { active: activeTab === 'public' }]" @click="switchTab('public')">
        公开区
      </view>
      <view :class="['tab-item', { active: activeTab === 'mine' }]" @click="switchTab('mine')">
        我的树洞
      </view>
    </view>
    
    <scroll-view scroll-y class="post-list" @scrolltolower="loadMore">
      <view v-for="post in displayPosts" :key="post.id" class="post-card" @click="goToDetail(post.id)">
        <view class="post-header">
          <view class="post-avatar">
            <image v-if="post.avatarUrl" :src="post.avatarUrl" mode="aspectFill" />
            <text v-else>{{ post.nickname?.[0] || '我' }}</text>
          </view>
          <view class="post-info">
            <text class="post-nickname">{{ post.nickname || '匿名' }}</text>
            <text class="post-meta">{{ post.daysToRetirement }}天 · {{ post.timeAgo }}</text>
          </view>
        </view>
        
        <view class="post-content">
          <text>{{ post.content }}</text>
        </view>
        
        <view class="post-images" v-if="post.images && post.images.length > 0">
          <image 
            v-for="(img, idx) in post.images.slice(0, 9)" 
            :key="idx" 
            :src="img" 
            mode="aspectFill"
            class="post-image"
          />
        </view>
        
        <view class="post-tags" v-if="post.mood">
          <text class="tag">{{ moodMap[post.mood] || post.mood }}</text>
        </view>
        
        <view class="post-footer">
          <view class="footer-item" @click.stop="toggleLike(post)">
            <text>{{ post.likesCount || 0 }}</text>
          </view>
          <view class="footer-item">
            <text>{{ post.commentsCount || 0 }}</text>
          </view>
        </view>
      </view>
      
      <view v-if="displayPosts.length === 0" class="empty">
        <text class="empty-icon">🌳</text>
        <text class="empty-text">还没有树洞内容</text>
        <text class="empty-hint">成为第一个分享的人吧</text>
      </view>
    </scroll-view>
    
    <view class="publish-btn" @click="goToPublish">
      <text>+</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getStorage } from '@/utils/storage'

interface Post {
  id: number
  userId: number
  nickname: string
  avatarUrl: string
  content: string
  images: string[]
  mood: string
  isPublic: boolean
  daysToRetirement: number
  likesCount: number
  commentsCount: number
  timeAgo: string
}

const activeTab = ref('public')
const publicPosts = ref<Post[]>([])
const myPosts = ref<Post[]>([])
const userInfo = getStorage('userInfo')

const moodMap: Record<string, string> = {
  happy: '开心',
  tired: '疲惫',
  want_retire: '想退休',
  hardworking: '努力',
  slacking: '摸鱼',
  healing: '治愈'
}

const displayPosts = computed(() => {
  return activeTab.value === 'public' ? publicPosts.value : myPosts.value
})

function switchTab(tab: string) {
  activeTab.value = tab
}

function loadPosts() {
  const stored = getStorage('treeholePosts')
  if (stored) {
    const allPosts = stored as Post[]
    publicPosts.value = allPosts.filter(p => p.isPublic)
    myPosts.value = allPosts.filter(p => p.userId === userInfo?.id)
  }
}

function loadMore() {
  // 分页加载逻辑
}

function goToDetail(id: number) {
  uni.navigateTo({
    url: `/pages/treehole/detail?id=${id}`
  })
}

function goToPublish() {
  uni.navigateTo({
    url: '/pages/treehole/publish'
  })
}

function toggleLike(post: Post) {
  // 点赞逻辑
  post.likesCount = (post.likesCount || 0) + 1
}

onMounted(() => {
  loadPosts()
})
</script>

<style lang="scss" scoped>
.treehole-container {
  min-height: 100vh;
  background: #FAFAFA;
}

.tab-bar {
  display: flex;
  background: #fff;
  padding: 0 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
  position: sticky;
  top: 0;
  z-index: 10;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 28rpx 0;
  font-size: 28rpx;
  color: #999;
  position: relative;
  
  &.active {
    color: #7BA7BC;
    font-weight: 600;
    
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 60rpx;
      height: 6rpx;
      background: #7BA7BC;
      border-radius: 3rpx;
    }
  }
}

.post-list {
  padding: 24rpx;
  padding-bottom: 120rpx;
}

.post-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.post-header {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
}

.post-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: #7BA7BC;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  overflow: hidden;
  
  image {
    width: 100%;
    height: 100%;
  }
  
  text {
    color: #fff;
    font-size: 28rpx;
    font-weight: 600;
  }
}

.post-info {
  .post-nickname {
    display: block;
    font-size: 28rpx;
    font-weight: 500;
    color: #333;
  }
  
  .post-meta {
    font-size: 24rpx;
    color: #ccc;
  }
}

.post-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.7;
  margin-bottom: 16rpx;
}

.post-images {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-bottom: 16rpx;
}

.post-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
  object-fit: cover;
}

.post-tags {
  margin-bottom: 16rpx;
  
  .tag {
    display: inline-block;
    padding: 8rpx 20rpx;
    background: #F5E6D3;
    color: #7BA7BC;
    border-radius: 20rpx;
    font-size: 24rpx;
  }
}

.post-footer {
  display: flex;
  gap: 40rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f5f5f5;
}

.footer-item {
  font-size: 26rpx;
  color: #999;
}

.empty {
  padding: 80rpx;
  text-align: center;
  
  .empty-icon {
    font-size: 80rpx;
    display: block;
    margin-bottom: 24rpx;
  }
  
  .empty-text {
    font-size: 28rpx;
    color: #333;
    display: block;
  }
  
  .empty-hint {
    font-size: 24rpx;
    color: #ccc;
    display: block;
    margin-top: 12rpx;
  }
}

.publish-btn {
  position: fixed;
  right: 32rpx;
  bottom: 32rpx;
  width: 100rpx;
  height: 100rpx;
  background: #7BA7BC;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(123, 167, 188, 0.4);
  
  text {
    font-size: 56rpx;
    color: #fff;
    font-weight: 300;
  }
}
</style>
