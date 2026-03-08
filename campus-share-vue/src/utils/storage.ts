const PREFIX = 'CAMPUS_'

export const storage = {
  set(key: string, value: any) {
    localStorage.setItem(PREFIX + key, JSON.stringify(value))
  },
  get(key: string) {
    const item = localStorage.getItem(PREFIX + key)
    try {
      return item ? JSON.parse(item) : null
    } catch {
      return item
    }
  },
  remove(key: string) {
    localStorage.removeItem(PREFIX + key)
  },
  clear() {
    localStorage.clear()
  }
}