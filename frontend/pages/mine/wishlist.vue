<template>
  <view class="wishlist-container">
    <view class="add-section">
      <input 
        v-model="newWish" 
        class="wish-input" 
        placeholder="添加你的自由愿望..." 
        @keyup.enter="addWish"
      />
      <button class="add-btn" @click="addWish">添加</button>
    </view>
    
    <view class="wish-list">
      <view 
        v-for="(item, index) in wishList" 
        :key="index" 
        class="wish-item"
      >
        <checkbox 
          :checked="item.completed" 
          color="#7BA7BC"
          @click="toggleWish(index)"
        />
        <text :class="['wish-text', { completed: item.completed }]">{{ item.content }}</text>
        <text class="delete-btn" @click="deleteWish(index)">×</text>
      </view>
      
      <view v-if="wishList.length === 0" class="empty">
        <text>还没有愿望清单</text>
        <text class="empty-hint">添加你的第一个自由愿望吧</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getStorage, setStorage } from '@/utils/storage'

interface Wish {
  content: string
  completed: boolean
}

const wishList = ref<Wish[]>([])
const newWish = ref('')

function loadWishList() {
  const stored = getStorage('wishList')
  if (stored) {
    wishList.value = stored
  }
}

function saveWishList() {
  setStorage('wishList', wishList.value)
}

function addWish() {
  if (!newWish.value.trim()) {
    uni.showToast({
      title: '请输入愿望',
      icon: 'none'
    })
    return
  }
  
  wishList.value.unshift({
    content: newWish.value.trim(),
    completed: false
  })
  
  newWish.value = ''
  saveWishList()
}

function toggleWish(index: number) {
  wishList.value[index].completed = !wishList.value[index].completed
  saveWishList()
}

function deleteWish(index: number) {
  wishList.value.splice(index, 1)
  saveWishList()
}

onMounted(() => {
  loadWishList()
})
</script>

<style lang="scss" scoped>
.wishlist-container {
  min-height: 100vh;
  padding: 32rpx;
  background: #FAFAFA;
}

.add-section {
  display: flex;
  gap: 20rpx;
  margin-bottom: 32rpx;
}

.wish-input {
  flex: 1;
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  font-size: 28rpx;
  border: 1rpx solid #eee;
}

.add-btn {
  background: #7BA7BC;
  color: #fff;
  border-radius: 16rpx;
  padding: 0 32rpx;
  font-size: 28rpx;
  line-height: 72rpx;
  
  &:active {
    opacity: 0.8;
  }
}

.wish-list {
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.wish-item {
  display: flex;
  align-items: center;
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
  
  &:last-child {
    border-bottom: none;
  }
}

.wish-text {
  flex: 1;
  font-size: 28rpx;
  color: #333;
  margin-left: 16rpx;
  
  &.completed {
    text-decoration: line-through;
    color: #ccc;
  }
}

.delete-btn {
  font-size: 40rpx;
  color: #ccc;
  padding: 0 16rpx;
  
  &:active {
    color: #E8B4B8;
  }
}

.empty {
  padding: 80rpx 40rpx;
  text-align: center;
  
  text {
    display: block;
    color: #999;
    font-size: 28rpx;
  }
  
  .empty-hint {
    font-size: 24rpx;
    color: #ccc;
    margin-top: 12rpx;
  }
}
</style>
