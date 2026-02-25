<template>
  <view class="detail-container">
    <view class="post-card">
      <view class="post-header">
        <view class="post-avatar">
          <text>{{ post.nickname?.[0] || '我' }}</text>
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
          v-for="(img, idx) in post.images" 
          :key="idx" 
          :src="img" 
          mode="aspectFill"
          class="post-image"
        />
      </view>
      
      <view class="post-tags" v-if="post.mood">
        <text class="tag">{{ moodMap[post.mood] || post.mood }}</text>
      </view>
      
      <view class="post-actions">
        <view class="action-item" @click="handleLike">
          <text>{{ isLiked ? '❤️' : '🤍' }} {{ post.likesCount || 0 }}</text>
        </view>
        <view class="action-item">
          <text>💬 {{ post.commentsCount || 0 }}</text>
        </view>
      </view>
    </view>
    
    <view class="comments-section">
      <text class="section-title">评论</text>
      
      <view v-for="comment in comments" :key="comment.id" class="comment-item">
        <text class="comment-nickname">{{ comment.nickname }}</text>
        <text class="comment-content">{{ comment.content }}</text>
        <text class="comment-time">{{ comment.timeAgo }}</text>
      </view>
      
      <view v-if="comments.length === 0" class="empty-comments">
        <text>还没有评论</text>
      </view>
    </view>
    
    <view class="input-bar">
      <input 
        v-model="commentText" 
        class="comment-input" 
        placeholder="说点什么..." 
        @confirm="submitComment"
      />
      <button class="send-btn" @click="submitComment">发送</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getStorage, setStorage } from '@/utils/storage'

interface Comment {
  id: number
  postId: number
  nickname: string
  content: string
  timeAgo: string
}

const post = ref<any>({})
const comments = ref<Comment[]>([])
const commentText = ref('')
const isLiked = ref(false)

const moodMap: Record<string, string> = {
  happy: '开心',
  tired: '疲惫',
  want_retire: '想退休',
  hardworking: '努力',
  slacking: '摸鱼',
  healing: '治愈'
}

onLoad((options) => {
  const id = Number(options?.id)
  const stored = getStorage('treeholePosts') || []
  const found = stored.find((p: any) => p.id === id)
  if (found) {
    post.value = found
  }
  
  const storedComments = getStorage('treeholeComments') || []
  comments.value = (storedComments as Comment[]).filter(c => c.postId === id)
})

function handleLike() {
  isLiked.value = !isLiked.value
  if (isLiked.value) {
    post.value.likesCount = (post.value.likesCount || 0) + 1
  }
}

function submitComment() {
  if (!commentText.value.trim()) return
  
  const userInfo = getStorage('userInfo')
  const newComment: Comment = {
    id: Date.now(),
    postId: post.value.id,
    nickname: userInfo?.nickname || '打工人',
    content: commentText.value,
    timeAgo: '刚刚'
  }
  
  comments.value.unshift(newComment)
  
  const stored = getStorage('treeholeComments') || []
  setStorage('treeholeComments', [newComment, ...stored])
  
  post.value.commentsCount = (post.value.commentsCount || 0) + 1
  commentText.value = ''
}
</script>

<style lang="scss" scoped>
.detail-container {
  min-height: 100vh;
  padding: 24rpx;
  background: #FAFAFA;
  padding-bottom: 140rpx;
}

.post-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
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
  }
  
  .post-meta {
    font-size: 24rpx;
    color: #ccc;
  }
}

.post-content {
  font-size: 28rpx;
  line-height: 1.7;
  margin-bottom: 20rpx;
}

.post-images {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.post-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
}

.post-tags {
  margin-bottom: 20rpx;
  
  .tag {
    display: inline-block;
    padding: 8rpx 20rpx;
    background: #F5E6D3;
    color: #7BA7BC;
    border-radius: 20rpx;
    font-size: 24rpx;
  }
}

.post-actions {
  display: flex;
  gap: 40rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f5f5f5;
}

.action-item {
  font-size: 26rpx;
  color: #999;
}

.comments-section {
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  display: block;
  margin-bottom: 20rpx;
}

.comment-item {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
  
  &:last-child {
    border-bottom: none;
  }
}

.comment-nickname {
  font-size: 26rpx;
  font-weight: 500;
  color: #333;
  margin-right: 12rpx;
}

.comment-content {
  font-size: 26rpx;
  color: #666;
}

.comment-time {
  font-size: 22rpx;
  color: #ccc;
  display: block;
  margin-top: 8rpx;
}

.empty-comments {
  padding: 40rpx;
  text-align: center;
  color: #ccc;
}

.input-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #fff;
  padding: 20rpx 24rpx;
  display: flex;
  gap: 16rpx;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.comment-input {
  flex: 1;
  background: #f5f5f5;
  border-radius: 32rpx;
  padding: 16rpx 24rpx;
  font-size: 26rpx;
}

.send-btn {
  background: #7BA7BC;
  color: #fff;
  border-radius: 32rpx;
  padding: 0 32rpx;
  font-size: 26rpx;
  line-height: 64rpx;
  
  &:active {
    opacity: 0.8;
  }
}
</style>
