<template>
  <view class="index-container">
    <view class="countdown-section">
      <text class="countdown-title">距离自由还有</text>
      <view class="countdown-display">
        <view class="time-item">
          <text class="time-value">{{ countdown.days }}</text>
          <text class="time-label">天</text>
        </view>
        <text class="time-separator">:</text>
        <view class="time-item">
          <text class="time-value">{{ countdown.hours }}</text>
          <text class="time-label">时</text>
        </view>
        <text class="time-separator">:</text>
        <view class="time-item">
          <text class="time-value">{{ countdown.minutes }}</text>
          <text class="time-label">分</text>
        </view>
        <text class="time-separator">:</text>
        <view class="time-item">
          <text class="time-value">{{ countdown.seconds }}</text>
          <text class="time-label">秒</text>
        </view>
      </view>
    </view>
    
    <view class="progress-section">
      <view class="progress-card">
        <text class="progress-label">人生进度</text>
        <view class="progress-bar-wrapper">
          <view class="progress-bar">
            <view class="progress-fill life" :style="{ width: lifeProgress + '%' }"></view>
          </view>
          <text class="progress-value">{{ lifeProgress.toFixed(1) }}%</text>
        </view>
      </view>
      
      <view class="progress-card">
        <text class="progress-label">退休进度</text>
        <view class="progress-bar-wrapper">
          <view class="progress-bar">
            <view class="progress-fill retirement" :style="{ width: retirementProgress + '%' }"></view>
          </view>
          <text class="progress-value">{{ retirementProgress.toFixed(1) }}%</text>
        </view>
      </view>
    </view>
    
    <view class="info-card">
      <view class="info-row">
        <text class="info-label">出生于</text>
        <text class="info-value">{{ userInfo.birthday || '未设置' }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">预计退休</text>
        <text class="info-value">{{ retirementDate || '未设置' }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">距离退休</text>
        <text class="info-value highlight">{{ daysToRetirement }} 天</text>
      </view>
    </view>
    
    <view class="edit-btn" @click="goToSetup">
      <text>编辑</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/store/user'
import { formatCountdown, calculateRetirementDate } from '@/utils/date'

const userStore = useUserStore()
const countdown = ref({ days: 0, hours: 0, minutes: 0, seconds: 0 })
let timer: ReturnType<typeof setInterval> | null = null

const userInfo = computed(() => userStore.userInfo)
const daysToRetirement = computed(() => userStore.daysToRetirement)
const lifeProgress = computed(() => userStore.lifeProgress)
const retirementProgress = computed(() => userStore.retirementProgress)
const retirementDate = computed(() => {
  if (!userInfo.value.birthday) return ''
  return calculateRetirementDate(userInfo.value.birthday, userInfo.value.retirementAge)
})

function updateCountdown() {
  if (daysToRetirement.value > 0) {
    countdown.value = formatCountdown(daysToRetirement.value)
  } else {
    countdown.value = { days: 0, hours: 0, minutes: 0, seconds: 0 }
  }
}

function goToSetup() {
  uni.navigateTo({
    url: '/pages/index/setup'
  })
}

onMounted(() => {
  if (!userInfo.value.hasSetup) {
    uni.redirectTo({
      url: '/pages/index/setup'
    })
    return
  }
  updateCountdown()
  timer = setInterval(updateCountdown, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style lang="scss" scoped>
.index-container {
  min-height: 100vh;
  padding: 40rpx 32rpx;
  background: linear-gradient(180deg, #F5E6D3 0%, #FAFAFA 100%);
}

.countdown-section {
  text-align: center;
  padding: 60rpx 0;
}

.countdown-title {
  font-size: 32rpx;
  color: #666;
  margin-bottom: 32rpx;
  display: block;
}

.countdown-display {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.time-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: #7BA7BC;
  border-radius: 16rpx;
  padding: 24rpx 20rpx;
  min-width: 120rpx;
}

.time-value {
  font-size: 56rpx;
  font-weight: 700;
  color: #fff;
  line-height: 1;
}

.time-label {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 8rpx;
}

.time-separator {
  font-size: 48rpx;
  font-weight: 700;
  color: #7BA7BC;
  margin: 0 4rpx;
}

.progress-section {
  margin-top: 40rpx;
}

.progress-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.progress-label {
  font-size: 28rpx;
  color: #666;
  display: block;
  margin-bottom: 16rpx;
}

.progress-bar-wrapper {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.progress-bar {
  flex: 1;
  height: 16rpx;
  background: #f0f0f0;
  border-radius: 8rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 8rpx;
  transition: width 0.3s ease;
  
  &.life {
    background: linear-gradient(90deg, #7BA7BC, #E8B4B8);
  }
  
  &.retirement {
    background: linear-gradient(90deg, #E8B4B8, #F5E6D3);
  }
}

.progress-value {
  font-size: 28rpx;
  font-weight: 600;
  color: #7BA7BC;
  min-width: 80rpx;
  text-align: right;
}

.info-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-top: 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 0;
  
  &:not(:last-child) {
    border-bottom: 1rpx solid #f5f5f5;
  }
}

.info-label {
  font-size: 28rpx;
  color: #999;
}

.info-value {
  font-size: 28rpx;
  color: #333;
  
  &.highlight {
    color: #7BA7BC;
    font-weight: 600;
  }
}

.edit-btn {
  position: fixed;
  right: 32rpx;
  bottom: 100rpx;
  width: 100rpx;
  height: 100rpx;
  background: #7BA7BC;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(123, 167, 188, 0.4);
  
  text {
    color: #fff;
    font-size: 26rpx;
  }
}
</style>
