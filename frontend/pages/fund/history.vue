<template>
  <view class="history-container">
    <view class="stats-card">
      <view class="stat-item">
        <text class="stat-value">¥{{ totalSaved.toLocaleString() }}</text>
        <text class="stat-label">累计存入</text>
      </view>
      <view class="stat-item">
        <text class="stat-value">{{ records.length }}</text>
        <text class="stat-label">记录次数</text>
      </view>
      <view class="stat-item">
        <text class="stat-value">¥{{ average.toLocaleString() }}</text>
        <text class="stat-label">月均存入</text>
      </view>
    </view>
    
    <view class="record-list">
      <view v-for="item in records" :key="item.id" class="record-item">
        <view class="record-left">
          <text class="record-amount">+¥{{ item.amount.toLocaleString() }}</text>
          <text class="record-note">{{ item.note || '存款' }}</text>
        </view>
        <view class="record-right">
          <text class="record-date">{{ item.date }}</text>
        </view>
      </view>
      
      <view v-if="records.length === 0" class="empty">
        <text>暂无存款记录</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getStorage } from '@/utils/storage'

interface Record {
  id: number
  amount: number
  note: string
  date: string
}

const records = ref<Record[]>([])

const totalSaved = computed(() => {
  return records.value.reduce((sum, r) => sum + r.amount, 0)
})

const average = computed(() => {
  if (records.value.length === 0) return 0
  return totalSaved.value / records.value.length
})

onMounted(() => {
  const stored = getStorage('fundRecords')
  if (stored) {
    records.value = stored
  }
})
</script>

<style lang="scss" scoped>
.history-container {
  min-height: 100vh;
  padding: 32rpx;
  background: #FAFAFA;
}

.stats-card {
  display: flex;
  background: linear-gradient(135deg, #7BA7BC 0%, #E8B4B8 100%);
  border-radius: 24rpx;
  padding: 40rpx 20rpx;
  margin-bottom: 32rpx;
}

.stat-item {
  flex: 1;
  text-align: center;
  
  .stat-value {
    display: block;
    font-size: 36rpx;
    font-weight: 700;
    color: #fff;
    margin-bottom: 8rpx;
  }
  
  .stat-label {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.8);
  }
}

.record-list {
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.record-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
  
  &:last-child {
    border-bottom: none;
  }
}

.record-left {
  .record-amount {
    display: block;
    font-size: 32rpx;
    font-weight: 600;
    color: #7BA7BC;
    margin-bottom: 8rpx;
  }
  
  .record-note {
    font-size: 26rpx;
    color: #999;
  }
}

.record-right {
  .record-date {
    font-size: 26rpx;
    color: #ccc;
  }
}

.empty {
  padding: 80rpx;
  text-align: center;
  color: #999;
  font-size: 28rpx;
}
</style>
