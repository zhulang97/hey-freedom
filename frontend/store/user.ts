import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getStorage, setStorage, removeStorage } from '@/utils/storage'
import { calculateRetirementDays, calculateLifeProgress, calculateRetirementProgress } from '@/utils/date'

export interface UserInfo {
  id?: number
  openid?: string
  nickname?: string
  avatarUrl?: string
  birthday?: string
  gender?: number
  retirementAge: number
  hasSetup: boolean
}

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<UserInfo>({
    retirementAge: 60,
    hasSetup: false
  })
  
  const isLoggedIn = computed(() => !!userInfo.value.openid)
  
  const daysToRetirement = computed(() => {
    if (!userInfo.value.birthday) return 0
    return calculateRetirementDays(userInfo.value.birthday, userInfo.value.retirementAge)
  })
  
  const lifeProgress = computed(() => {
    if (!userInfo.value.birthday) return 0
    return calculateLifeProgress(userInfo.value.birthday, userInfo.value.retirementAge)
  })
  
  const retirementProgress = computed(() => {
    if (!userInfo.value.birthday) return 0
    return calculateRetirementProgress(userInfo.value.birthday, userInfo.value.retirementAge)
  })
  
  function initUser() {
    const stored = getStorage('userInfo')
    if (stored) {
      userInfo.value = { ...userInfo.value, ...stored }
    }
  }
  
  function saveUser(info: Partial<UserInfo>) {
    userInfo.value = { ...userInfo.value, ...info, hasSetup: true }
    setStorage('userInfo', userInfo.value)
  }
  
  function updateProfile(info: Partial<UserInfo>) {
    userInfo.value = { ...userInfo.value, ...info }
    setStorage('userInfo', userInfo.value)
  }
  
  function logout() {
    userInfo.value = { retirementAge: 60, hasSetup: false }
    removeStorage('userInfo')
  }
  
  return {
    userInfo,
    isLoggedIn,
    daysToRetirement,
    lifeProgress,
    retirementProgress,
    initUser,
    saveUser,
    updateProfile,
    logout
  }
})
