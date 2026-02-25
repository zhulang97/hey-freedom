export function calculateRetirementDays(birthday: string, retirementAge: number): number {
  const birth = new Date(birthday)
  const now = new Date()
  
  const retirementDate = new Date(birth)
  retirementDate.setFullYear(birth.getFullYear() + retirementAge)
  
  const diff = retirementDate.getTime() - now.getTime()
  const days = Math.ceil(diff / (1000 * 60 * 60 * 24))
  
  return days > 0 ? days : 0
}

export function calculateRetirementDate(birthday: string, retirementAge: number): string {
  const birth = new Date(birthday)
  const retirement = new Date(birth)
  retirement.setFullYear(birth.getFullYear() + retirementAge)
  
  return formatDate(retirement)
}

export function calculateLifeProgress(birthday: string, retirementAge: number): number {
  const birth = new Date(birthday)
  const now = new Date()
  
  const lifeSpan = retirementAge * 365
  const livedDays = (now.getTime() - birth.getTime()) / (1000 * 60 * 60 * 24)
  
  const progress = (livedDays / lifeSpan) * 100
  return Math.min(Math.max(progress, 0), 100)
}

export function calculateRetirementProgress(birthday: string, retirementAge: number): number {
  return calculateLifeProgress(birthday, retirementAge)
}

export function formatCountdown(days: number): { days: number; hours: number; minutes: number; seconds: number } {
  const totalSeconds = days * 24 * 60 * 60
  const d = Math.floor(totalSeconds / (24 * 60 * 60))
  const h = Math.floor((totalSeconds % (24 * 60 * 60)) / (60 * 60))
  const m = Math.floor((totalSeconds % (60 * 60)) / 60)
  const s = Math.floor(totalSeconds % 60)
  
  return { days: d, hours: h, minutes: m, seconds: s }
}

export function formatDate(date: Date | string): string {
  const d = typeof date === 'string' ? new Date(date) : date
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export function formatDateTime(date: Date | string): string {
  const d = typeof date === 'string' ? new Date(date) : date
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}

export function getRelativeTime(date: Date | string): string {
  const d = typeof date === 'string' ? new Date(date) : date
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  
  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return formatDate(d)
}

export function calculateMonthsToGoal(totalAmount: number, monthlyAmount: number, savedAmount: number): number {
  if (monthlyAmount <= 0) return 0
  const remaining = totalAmount - savedAmount
  if (remaining <= 0) return 0
  return Math.ceil(remaining / monthlyAmount)
}

export function calculateCompletionDate(months: number): string {
  const date = new Date()
  date.setMonth(date.getMonth() + months)
  return formatDate(date)
}
