/**
 * 日期格式化工具
 */
export const formatDateTime = (date: string | Date, format = 'YYYY-MM-DD HH:mm:ss'): string => {
  const d = typeof date === 'string' ? new Date(date) : date
  if (isNaN(d.getTime())) return ''

  const year = d.getFullYear()
  const month = d.getMonth() + 1
  const day = d.getDate()
  const hour = d.getHours()
  const minute = d.getMinutes()
  const second = d.getSeconds()

  const pad = (n: number) => (n < 10 ? '0' + n : n)

  return format
    .replace('YYYY', year.toString())
    .replace('MM', String(pad(month)))
    .replace('DD', String(pad(day)))
    .replace('HH', String(pad(hour)))
    .replace('mm', String(pad(minute)))
    .replace('ss', String(pad(second)));
}

export const formatDate = (date: string | Date): string => {
  return formatDateTime(date, 'YYYY-MM-DD')
}

export const formatTime = (date: string | Date): string => {
  return formatDateTime(date, 'HH:mm:ss')
}

export const timeAgo = (date: string | Date): string => {
  const d = typeof date === 'string' ? new Date(date) : date
  const now = new Date()
  const diff = now.getTime() - d.getTime()

  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)
  const months = Math.floor(days / 30)
  const years = Math.floor(months / 12)

  if (years > 0) return years + '年前'
  if (months > 0) return months + '个月前'
  if (days > 0) return days + '天前'
  if (hours > 0) return hours + '小时前'
  if (minutes > 0) return minutes + '分钟前'
  return '刚刚'
}