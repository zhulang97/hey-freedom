<template>
  <view class="setup-container">
    <view class="header">
      <text class="title">你好，打工人</text>
      <text class="subtitle">让我们一起为自由做准备</text>
    </view>
    
    <view class="form">
      <view class="form-item">
        <text class="label">出生日期</text>
        <picker mode="date" :value="birthday" :end="today" @change="onBirthdayChange">
          <view class="picker">
            <text :class="{ placeholder: !birthday }">{{ birthday || '请选择出生日期' }}</text>
          </view>
        </picker>
      </view>
      
      <view class="form-item">
        <text class="label">性别</text>
        <view class="gender-options">
          <view 
            v-for="item in genderOptions" 
            :key="item.value"
            :class="['gender-btn', { active: gender === item.value }]"
            @click="gender = item.value"
          >
            {{ item.label }}
          </view>
        </view>
      </view>
      
      <view class="form-item">
        <text class="label">预期退休年龄</text>
        <view class="age-options">
          <view 
            v-for="item in ageOptions" 
            :key="item"
            :class="['age-btn', { active: retirementAge === item }]"
            @click="retirementAge = item"
          >
            {{ item }}岁
          </view>
        </view>
      </view>
    </view>
    
    <view class="btn-wrapper">
      <button class="btn-primary" @click="handleSubmit">开始倒计时</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { formatDate } from '@/utils/date'

const userStore = useUserStore()

const birthday = ref('')
const gender = ref(0)
const retirementAge = ref(60)

const today = computed(() => formatDate(new Date()))

const genderOptions = [
  { label: '男', value: 1 },
  { label: '女', value: 2 },
  { label: '不设置', value: 0 }
]

const ageOptions = [50, 55, 60, 65]

function onBirthdayChange(e: any) {
  birthday.value = e.detail.value
}

function handleSubmit() {
  if (!birthday.value) {
    uni.showToast({
      title: '请选择出生日期',
      icon: 'none'
    })
    return
  }
  
  userStore.saveUser({
    birthday: birthday.value,
    gender: gender.value,
    retirementAge: retirementAge.value
  })
  
  uni.switchTab({
    url: '/pages/index/index'
  })
}
</script>

<style lang="scss" scoped>
.setup-container {
  min-height: 100vh;
  padding: 60rpx 48rpx;
  background: linear-gradient(180deg, #F5E6D3 0%, #FAFAFA 100%);
}

.header {
  text-align: center;
  margin-bottom: 80rpx;
  
  .title {
    display: block;
    font-size: 48rpx;
    font-weight: 600;
    color: #333;
    margin-bottom: 16rpx;
  }
  
  .subtitle {
    font-size: 28rpx;
    color: #999;
  }
}

.form {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.form-item {
  margin-bottom: 40rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  .label {
    display: block;
    font-size: 28rpx;
    color: #333;
    font-weight: 500;
    margin-bottom: 20rpx;
  }
}

.picker {
  border: 1rpx solid #E0E0E0;
  border-radius: 16rpx;
  padding: 24rpx;
  font-size: 28rpx;
  
  .placeholder {
    color: #999;
  }
}

.gender-options, .age-options {
  display: flex;
  gap: 20rpx;
}

.gender-btn, .age-btn {
  flex: 1;
  padding: 20rpx;
  text-align: center;
  border-radius: 16rpx;
  border: 1rpx solid #E0E0E0;
  font-size: 28rpx;
  color: #666;
  
  &.active {
    background: #7BA7BC;
    border-color: #7BA7BC;
    color: #fff;
  }
}

.btn-wrapper {
  margin-top: 60rpx;
  
  .btn-primary {
    width: 100%;
    padding: 28rpx;
    font-size: 32rpx;
  }
}
</style>
