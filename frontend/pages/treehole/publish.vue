<template>
  <view class="publish-container">
    <textarea 
      v-model="content" 
      class="content-input" 
      placeholder="今天，我在为自由生活..." 
      maxlength="500"
    />
    
    <view class="word-count">
      <text>{{ content.length }}/500</text>
    </view>
    
    <view class="image-section">
      <view class="image-list">
        <view v-for="(img, idx) in images" :key="idx" class="image-item">
          <image :src="img" mode="aspectFill" />
          <text class="remove-btn" @click="removeImage(idx)">×</text>
        </view>
        <view v-if="images.length < 9" class="add-image" @click="chooseImage">
          <text>+</text>
        </view>
      </view>
    </view>
    
    <view class="mood-section">
      <text class="section-label">心情标签</text>
      <view class="mood-options">
        <view 
          v-for="item in moodOptions" 
          :key="item.value"
          :class="['mood-btn', { active: mood === item.value }]"
          @click="mood = item.value"
        >
          {{ item.label }}
        </view>
      </view>
    </view>
    
    <view class="privacy-section">
      <text class="section-label">发布权限</text>
      <view class="privacy-options">
        <view 
          :class="['privacy-btn', { active: isPublic }]"
          @click="isPublic = true"
        >
          公开可见
        </view>
        <view 
          :class="['privacy-btn', { active: !isPublic }]"
          @click="isPublic = false"
        >
          仅自己可见
        </view>
      </view>
    </view>
    
    <view class="footer">
      <text class="auto-text">自动附带：距离自由还有 {{ daysToRetirement }} 天</text>
      <button class="publish-btn" @click="handlePublish">发布</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { getStorage, setStorage } from '@/utils/storage'
import { formatDate } from '@/utils/date'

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

const content = ref('')
const images = ref<string[]>([])
const mood = ref('')
const isPublic = ref(true)

const userInfo = getStorage('userInfo')

const daysToRetirement = computed(() => {
  if (!userInfo?.birthday) return 0
  const birth = new Date(userInfo.birthday)
  const now = new Date()
  const retirement = new Date(birth)
  retirement.setFullYear(birth.getFullYear() + (userInfo.retirementAge || 60))
  const diff = retirement.getTime() - now.getTime()
  return Math.ceil(diff / (1000 * 60 * 60 * 24))
})

const moodOptions = [
  { label: '开心', value: 'happy' },
  { label: '疲惫', value: 'tired' },
  { label: '想退休', value: 'want_retire' },
  { label: '努力', value: 'hardworking' },
  { label: '摸鱼', value: 'slacking' },
  { label: '治愈', value: 'healing' }
]

function chooseImage() {
  uni.chooseImage({
    count: 9 - images.value.length,
    success: (res) => {
      images.value = [...images.value, ...res.tempFilePaths]
    }
  })
}

function removeImage(idx: number) {
  images.value.splice(idx, 1)
}

function handlePublish() {
  if (!content.value.trim()) {
    uni.showToast({ title: '请输入内容', icon: 'none' })
    return
  }
  
  const newPost: Post = {
    id: Date.now(),
    userId: userInfo?.id || 0,
    nickname: userInfo?.nickname || '打工人',
    avatarUrl: userInfo?.avatarUrl || '',
    content: content.value,
    images: images.value,
    mood: mood.value,
    isPublic: isPublic.value,
    daysToRetirement: daysToRetirement.value,
    likesCount: 0,
    commentsCount: 0,
    timeAgo: '刚刚'
  }
  
  const stored = getStorage('treeholePosts') || []
  const posts = [newPost, ...stored]
  setStorage('treeholePosts', posts)
  
  uni.showToast({ title: '发布成功', icon: 'success' })
  
  setTimeout(() => {
    uni.navigateBack()
  }, 1000)
}
</script>

<style lang="scss" scoped>
.publish-container {
  min-height: 100vh;
  padding: 32rpx;
  background: #FAFAFA;
  padding-bottom: 200rpx;
}

.content-input {
  width: 100%;
  min-height: 300rpx;
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
  font-size: 28rpx;
  line-height: 1.7;
  box-sizing: border-box;
}

.word-count {
  text-align: right;
  padding: 16rpx 0;
  
  text {
    font-size: 24rpx;
    color: #ccc;
  }
}

.image-section {
  margin-bottom: 32rpx;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.image-item {
  position: relative;
  width: 180rpx;
  height: 180rpx;
  
  image {
    width: 100%;
    height: 100%;
    border-radius: 16rpx;
  }
  
  .remove-btn {
    position: absolute;
    top: -10rpx;
    right: -10rpx;
    width: 40rpx;
    height: 40rpx;
    background: rgba(0, 0, 0, 0.5);
    color: #fff;
    border-radius: 50%;
    text-align: center;
    line-height: 36rpx;
    font-size: 32rpx;
  }
}

.add-image {
  width: 180rpx;
  height: 180rpx;
  background: #fff;
  border-radius: 16rpx;
  border: 2rpx dashed #ddd;
  display: flex;
  align-items: center;
  justify-content: center;
  
  text {
    font-size: 56rpx;
    color: #ccc;
  }
}

.mood-section, .privacy-section {
  margin-bottom: 32rpx;
}

.section-label {
  display: block;
  font-size: 28rpx;
  color: #666;
  margin-bottom: 16rpx;
}

.mood-options, .privacy-options {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.mood-btn, .privacy-btn {
  padding: 16rpx 28rpx;
  background: #fff;
  border-radius: 24rpx;
  font-size: 26rpx;
  color: #666;
  border: 1rpx solid #eee;
  
  &.active {
    background: #7BA7BC;
    border-color: #7BA7BC;
    color: #fff;
  }
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #fff;
  padding: 24rpx 32rpx;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.auto-text {
  font-size: 24rpx;
  color: #ccc;
  flex: 1;
}

.publish-btn {
  background: #7BA7BC;
  color: #fff;
  border-radius: 32rpx;
  padding: 20rpx 48rpx;
  font-size: 28rpx;
  
  &:active {
    opacity: 0.8;
  }
}
</style>
