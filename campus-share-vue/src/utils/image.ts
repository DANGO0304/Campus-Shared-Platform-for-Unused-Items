/**
 * 处理图片路径，将相对路径转换为完整的 URL
 * @param path 图片路径
 * @returns 完整的图片 URL
 */
export const getImageUrl = (path: string | undefined): string => {
  if (!path) {
    return '/vite.svg'
  }
  
  // 如果已经是完整的 URL，直接返回
  if (path.startsWith('http://') || path.startsWith('https://')) {
    return path
  }
  
  // 如果是相对路径，添加后端服务的基础 URL
  // 根据 vite.config.ts 中的代理配置，后端服务运行在 http://localhost:8080
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
  
  // 确保 baseUrl 不以 / 结尾
  const normalizedBaseUrl = baseUrl.endsWith('/') ? baseUrl.slice(0, -1) : baseUrl
  
  // 确保 path 以 / 开头
  const normalizedPath = path.startsWith('/') ? path : `/${path}`
  
  return `${normalizedBaseUrl}${normalizedPath}`
}
