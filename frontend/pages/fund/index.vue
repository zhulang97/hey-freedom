<template>
  <view class="fund-container">
    <view class="goal-card" v-if="goal.totalAmount">
      <view class="goal-header">
        <text class="goal-title">退休存钱目标</text>
        <text class="edit-btn" @click="editGoal">编辑</text>
      </view>
      
      <view class="goal-amount">
        <text class="current">¥{{ goal.savedAmount.toLocaleString() }}</text>
        <text class="separator">/</text>
        <text class="total">¥{{ goal.totalAmount.toLocaleString() }}</text>
      </view>
      
      <view class="progress-wrapper">
        <view class="progress-bar">
          <view class="progress-fill" :style="{ width: progressPercent + '%' }"></view>
        </view>
        <text class="progress-text">{{ progressPercent.toFixed(1) }}%</text>
      </view>
      
      <view class="stats-row">
        <view class="stat-item">
          <text class="stat-value">¥{{ goal.monthlyAmount.toLocaleString() }}</text>
          <text class="stat-label">每月存入</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ monthsLeft }}</text>
          <text class="stat-label">还差几个月</text>
        </view>
        <view class="stat-item">
          <text class="stat-value">{{ completionDate }}</text>
          <text class="stat-label">预计完成</text>
        </view>
      </view>
    </view>
    
    <view class="empty-goal" v-else @click="editGoal">
      <text class="empty-icon">💰</text>
      <text class="empty-text">设置你的退休存钱目标</text>
      <text class="empty-hint">点击开始规划</text>
    </view>
    
    <view class="action-btn" @click="addRecord" v-if="goal.totalAmount">
      <text>记一笔</text>
    </view>
    
    <view class="recent-records" v-if="records.length > 0">
      <view class="section-header">
        <text class="section-title">最近记录</text>
        <text class="view-all" @click="viewHistory">查看全部</text>
      </view>
      
      <view class="record-list">
        <view v-for="item in records.slice(0, 5)" :key="item.id" class="record-item">
          <view class="record-info">
            <text class="record-amount">+¥{{ item.amount.toLocaleString() }}</text>
            <text class="record-note">{{ item.note || '存款' }}</text>
          </view>
          <text class="record-date">{{ item.date }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getStorage, setStorage } from '@/utils/storage'
import { calculateMonthsToGoal, calculateCompletionDate, formatDate } from '@/utils/date'

interface Goal {
  totalAmount: number
  monthlyAmount: number
  savedAmount: number
  startDate: string
}

interface Record {
  id: number
  amount: number
  note: string
  date: string
}

const goal = ref<Goal>({
  totalAmount: 0,
  monthlyAmount: 0,
  savedAmount: 0,
  startDate: ''
})

const records = ref<Record[]>([])

const progressPercent = computed(() => {
  if (!goal.value.totalAmount) return 0
  return (goal.value.savedAmount / goal.value.totalAmount) * 100
})

const monthsLeft = computed(() => {
  return calculateMonthsToGoal(
    goal.value.totalAmount,
    goal.value.monthlyAmount,
    goal.value.savedAmount
  )
})

const completionDate = computed(() => {
  if (monthsLeft.value === 0) return '已达成'
  return calculateCompletionDate(monthsLeft.value)
})

function loadData() {
  const storedGoal = getStorage('fundGoal')
  const storedRecords = getStorage('fundRecords')
  
  if (storedGoal) {
    goal.value = storedGoal
  }
  
  if (storedRecords) {
    records.value = storedRecords
    const total = storedRecords.reduce((sum: number, r: Record) => sum + r.amount, 0)
    goal.value.savedAmount = total
  }
}

function editGoal() {
  uni.showModal({
    title: '设置目标',
    editable: true,
    placeholderText: '目标总金额（如：500000）',
    success: (res) => {
      if (res.confirm && res.value) {
        const totalAmount = parseFloat(res.value) || 0
        uni.showModal({
          title: '每月存入',
          editable: true,
          placeholderText: '每月存入金额（如：2000）',
          success: (res2) => {
            if (res2.confirm && res2.value) {
              const monthlyAmount = parseFloat(res2.value) || 0
              goal.value = {
                totalAmount,
                monthlyAmount,
                savedAmount: goal.value.savedAmount,
                startDate: formatDate(new Date())
              }
              setStorage('fundGoal', goal.value)
            }
          }
        })
      }
    }
  })
}

function addRecord() {
  uni.showModal({
    title: '记一笔存款',
    editable: true,
    placeholderText: '存款金额',
    success: (res) => {
      if (res.confirm && res.value) {
        const amount = parseFloat(res.value) || 0
        if (amount <= 0) {
          uni.showToast({ title: '请输入有效金额', icon: 'none' })
          return
        }
        
        const newRecord: Record = {
          id: Date.now(),
          amount,
          note: '',
          date: formatDate(new Date())
        }
        
        records.value.unshift(newRecord)
        goal.value.savedAmount += amount
        
        setStorage('fundRecords', records.value)
        setStorage('fundGoal', goal.value)
        
        uni.showToast({ title: '记录成功', icon: 'success' })
      }
    }
  })
}

function viewHistory() {
  uni.navigateTo({
    url: '/pages/fund/history'
  })
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.fund-container {
  min-height: 100vh;
  padding: 32rpx;
  background: #FAFAFA;
}

.goal-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.goal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.goal-title {
  font-size: 28rpx;
  color: #666;
}

.edit-btn {
  font-size: 26rpx;
  color: #7BA7BC;
}

.goal-amount {
  text-align: center;
  margin-bottom: 32rpx;
  
  .current {
    font-size: 56rpx;
    font-weight: 700;
    color: #7BA7BC;
  }
  
  .separator {
    font-size: 36rpx;
    color: #ccc;
    margin: 0 8rpx;
  }
  
  .total {
    font-size: 32rpx;
    color: #999;
  }
}

.progress-wrapper {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 40rpx;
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
  background: linear-gradient(90deg, #7BA7BC, #E8B4B8);
  border-radius: 8rpx;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 28rpx;
  font-weight: 600;
  color: #7BA7BC;
  min-width: 80rpx;
  text-align: right;
}

.stats-row {
  display: flex;
  justify-content: space-between;
}

.stat-item {
  text-align: center;
  flex: 1;
  
  .stat-value {
    display: block;
    font-size: 32rpx;
    font-weight: 600;
    color: #333;
    margin-bottom: 8rpx;
  }
  
  .stat-label {
    font-size: 24rpx;
    color: #999;
  }
}

.empty-goal {
  background: #fff;
  border-radius: 24rpx;
  padding: 80rpx 40rpx;
  text-align: center;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
  
  .empty-icon {
    font-size: 80rpx;
    display: block;
    margin-bottom: 24rpx;
  }
  
  .empty-text {
    font-size: 32rpx;
    color: #333;
    display: block;
  }
  
  .empty-hint {
    font-size: 26rpx;
    color: #7BA7BC;
    display: block;
    margin-top: 12rpx;
  }
}

.action-btn {
  background: #7BA7BC;
  color: #fff;
  border-radius: 50rpx;
  padding: 28rpx;
  text-align: center;
  font-size: 30rpx;
  margin-top: 32rpx;
  box-shadow: 0 8rpx 24rpx rgba(123, 167, 188, 0.4);
  
  &:active {
    opacity: 0.8;
  }
}

.recent-records {
  margin-top: 40rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.view-all {
  font-size: 26rpx;
  color: #7BA7BC;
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
  padding: 28rpx 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
  
  &:last-child {
    border-bottom: none;
  }
}

.record-info {
  .record-amount {
    display: block;
    font-size: 30rpx;
    font-weight: 600;
    color: #7BA7BC;
  }
  
  .record-note {
    font-size: 24rpx;
    color: #999;
  }
}

.record-date {
  font-size: 24rpx;
  color: #ccc;
}
</style>
