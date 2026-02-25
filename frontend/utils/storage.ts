export function getStorage(key: string): any {
  try {
    const value = uni.getStorageSync(key)
    return value ? JSON.parse(value) : null
  } catch (e) {
    console.error('getStorage error:', e)
    return null
  }
}

export function setStorage(key: string, value: any): boolean {
  try {
    uni.setStorageSync(key, JSON.stringify(value))
    return true
  } catch (e) {
    console.error('setStorage error:', e)
    return false
  }
}

export function removeStorage(key: string): boolean {
  try {
    uni.removeStorageSync(key)
    return true
  } catch (e) {
    console.error('removeStorage error:', e)
    return false
  }
}

export function clearStorage(): boolean {
  try {
    uni.clearStorageSync()
    return true
  } catch (e) {
    console.error('clearStorage error:', e)
    return false
  }
}
