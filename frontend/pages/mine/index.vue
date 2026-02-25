<template>
  <view class="mine-container">
    <view class="user-card">
      <view class="avatar">
        <image v-if="userInfo.avatarUrl" :src="userInfo.avatarUrl" mode="aspectFill" />
        <text v-else class="avatar-placeholder">{{ userInfo.nickname?.[0] || '我' }}</text>
      </view>
      <view class="user-info">
        <text class="nickname">{{ userInfo.nickname || '打工人' }}</text>
        <text class="retirement-info">距离自由还有 {{ daysToRetirement }} 天</text>
      </view>
    </view>
    
    <view class="menu-section">
      <view class="menu-item" @click="goToWishlist">
        <view class="menu-left">
          <text class="menu-icon">✨</text>
          <text class="menu-text">自由愿望清单</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
      
      <view class="menu-item" @click="generatePoster">
        <view class="menu-left">
          <text class="menu-icon">🖼️</text>
          <text class="menu-text">生成壁纸</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
    </view>
    
    <view class="menu-section">
      <view class="menu-item" @click="toggleTheme">
        <view class="menu-left">
          <text class="menu-icon">🌓</text>
          <text class="menu-text">{{ isDark ? '浅色模式' : '深色模式' }}</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
      
      <view class="menu-item" @click="goToSetup">
        <view class="menu-left">
          <text class="menu-icon">⚙️</text>
          <text class="menu-text">编辑资料</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
    </view>
    
    <view class="menu-section">
      <view class="menu-item" @click="showAbout">
        <view class="menu-left">
          <text class="menu-icon">ℹ️</text>
          <text class="menu-text">关于我们</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
      
      <view class="menu-item" @click="clearCache">
        <view class="menu-left">
          <text class="menu-icon">🗑️</text>
          <text class="menu-text">清除缓存</text>
        </view>
        <text class="menu-arrow">›</text>
      </view>
    </view>
    
    <view class="version">喂自由 v1.0.0</view>
    
    <canvas canvas-id="poster-canvas" style="width: 375px; height: 600px; position: fixed; left: -9999px; top: -9999px;"></canvas>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { getStorage, setStorage, clearStorage } from '@/utils/storage'
import { calculateRetirementDate } from '@/utils/date'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)
const daysToRetirement = computed(() => userStore.daysToRetirement)
const lifeProgress = computed(() => userStore.lifeProgress)
const retirementProgress = computed(() => userStore.retirementProgress)

const isDark = ref(false)

function goToWishlist() {
  uni.navigateTo({
    url: '/pages/mine/wishlist'
  })
}

function goToSetup() {
  uni.navigateTo({
    url: '/pages/index/setup'
  })
}

function toggleTheme() {
  isDark.value = !isDark.value
  setStorage('theme', isDark.value ? 'dark' : 'light')
  uni.showToast({
    title: isDark.value ? '已切换深色模式' : '已切换浅色模式',
    icon: 'none'
  })
}

function generatePoster() {
  if (!userInfo.value.birthday) {
    uni.showToast({
      title: '请先设置生日',
      icon: 'none'
    })
    return
  }

  uni.showLoading({ title: '生成中...' })

  const ctx = uni.createCanvasContext('poster-canvas')
  
  const width = 375
  const height = 600
  
  const gradient = ctx.createLinearGradient(0, 0, 0, height)
  gradient.addColorStop(0, '#F5E6D3')
  gradient.addColorStop(1, '#FAFAFA')
  ctx.setFillStyle(gradient)
  ctx.fillRect(0, 0, width, height)
  
  ctx.setFillStyle('#333333')
  ctx.setFontSize(32)
  ctx.setTextAlign('center')
  ctx.fillText('喂自由', width / 2, 80)
  
  ctx.setFillStyle('#666666')
  ctx.setFontSize(16)
  ctx.fillText('距离自由还有', width / 2, 140)
  
  ctx.setFillStyle('#7BA7BC')
  ctx.setFontSize(64)
  ctx.setTextAlign('center')
  ctx.fillText(`${daysToRetirement.value}`, width / 2, 220)
  
  ctx.setFillStyle('#333333')
  ctx.setFontSize(20)
  ctx.fillText('天', width / 2, 260)
  
  ctx.setFillStyle('#999999')
  ctx.setFontSize(14)
  ctx.fillText(`出生于 ${userInfo.value.birthday}`, width / 2, 320)
  ctx.fillText(`预计退休 ${calculateRetirementDate(userInfo.value.birthday, userInfo.value.retirementAge)}`, width / 2, 345)
  
  ctx.setFillStyle('#f0f0f0')
  ctx.fillRect(50, 380, width - 100, 12)
  
  const progressWidth = (width - 100) * (retirementProgress.value / 100)
  ctx.setFillStyle('#7BA7BC')
  ctx.fillRect(50, 380, progressWidth, 12)
  
  ctx.setFillStyle('#666666')
  ctx.setFontSize(12)
  ctx.fillText(`人生进度 ${lifeProgress.value.toFixed(1)}%`, 50, 420)
  ctx.fillText(`退休进度 ${retirementProgress.value.toFixed(1)}%`, width - 50, 420)
  
  ctx.setFillStyle('#E8B4B8')
  ctx.setFontSize(14)
  ctx.setTextAlign('center')
  ctx.fillText('为退休倒数，为自由生活', width / 2, height - 40)
  
  ctx.draw(false, () => {
    setTimeout(() => {
      uni.canvasToTempFilePath({
        canvasId: 'poster-canvas',
        success: (res) => {
          uni.hideLoading()
          uni.saveImageToPhotosAlbum({
            filePath: res.tempFilePath,
            success: () => {
              uni.showToast({
                title: '已保存到相册',
                icon: 'success'
              })
            },
            fail: () => {
              uni.showToast({
                title: '请授权保存到相册',
                icon: 'none'
              })
            }
          })
        },
        fail: () => {
          uni.hideLoading()
          uni.showToast({
            title: '生成失败',
            icon: 'none'
          })
        }
      })
    }, 500)
  })
}

function showAbout() {
  uni.showModal({
    title: '关于我们',
    content: '喂自由 - 为退休倒数，为自由生活\n\n一款治愈系打工人工具',
    showCancel: false
  })
}

function clearCache() {
  uni.showModal({
    title: '清除缓存',
    content: '确定要清除所有缓存数据吗？',
    success: (res) => {
      if (res.confirm) {
        clearStorage()
        uni.showToast({
          title: '缓存已清除',
          icon: 'success'
        })
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.mine-container {
  min-height: 100vh;
  padding: 32rpx;
}

.user-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #7BA7BC 0%, #E8B4B8 100%);
  border-radius: 24rpx;
  padding: 40rpx;
  margin-bottom: 32rpx;
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  margin-right: 24rpx;
  
  image {
    width: 100%;
    height: 100%;
  }
  
  .avatar-placeholder {
    font-size: 48rpx;
    color: #fff;
    font-weight: 600;
  }
}

.user-info {
  flex: 1;
  
  .nickname {
    display: block;
    font-size: 36rpx;
    font-weight: 600;
    color: #fff;
    margin-bottom: 8rpx;
  }
  
  .retirement-info {
    font-size: 26rpx;
    color: rgba(255, 255, 255, 0.9);
  }
}

.menu-section {
  background: #fff;
  border-radius: 20rpx;
  margin-bottom: 24rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  border-bottom: 1rpx solid #f5f5f5;
  
  &:last-child {
    border-bottom: none;
  }
}

.menu-left {
  display: flex;
  align-items: center;
}

.menu-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.menu-text {
  font-size: 28rpx;
  color: #333;
}

.menu-arrow {
  font-size: 32rpx;
  color: #ccc;
}

.version {
  text-align: center;
  font-size: 24rpx;
  color: #ccc;
  margin-top: 40rpx;
}
</style>
