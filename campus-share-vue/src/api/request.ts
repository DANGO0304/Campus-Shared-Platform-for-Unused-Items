/**
 * API服务类
 * 提供网络请求的封装，包括请求拦截、响应拦截、错误处理和重试机制
 */
import axios, { AxiosError, AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { useUserStore } from '@/store/user'
import { showToast } from 'vant'

/**
 * API响应类型定义
 * @template T - 响应数据类型
 */
export interface ApiResponse<T = any> {
  code: number      // 响应状态码
  message: string   // 响应消息
  data: T          // 响应数据
}

/**
 * API服务配置接口
 */
interface ApiServiceConfig {
  baseURL?: string                // API基础URL
  timeout?: number                // 请求超时时间（毫秒）
  headers?: Record<string, string> // 请求头
  retryCount?: number             // 重试次数
  retryDelay?: number             // 重试延迟（毫秒）
}

/**
 * API服务类
 * 提供HTTP请求方法，包括GET、POST、PUT、DELETE和文件上传
 */
class ApiService {
  private instance: AxiosInstance  // Axios实例
  private config: ApiServiceConfig // 服务配置

  /**
   * 构造函数
   * @param config - 配置选项
   */
  constructor(config?: ApiServiceConfig) {
    // 合并默认配置和用户配置
    this.config = {
      baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
      timeout: 10000,
      headers: {
        'Content-Type': 'application/json'
      },
      retryCount: 3,
      retryDelay: 1000,
      ...config
    }

    // 创建Axios实例
    this.instance = axios.create({
      baseURL: this.config.baseURL,
      timeout: this.config.timeout,
      headers: this.config.headers
    })

    // 设置拦截器
    this.setupInterceptors()
  }

  /**
   * 设置请求和响应拦截器
   */
  private setupInterceptors() {
    // 请求拦截器
    this.instance.interceptors.request.use(
      (config) => {
        // 添加认证令牌
        const userStore = useUserStore()
        if (userStore.token) {
          config.headers['Authorization'] = `Bearer ${userStore.token}`
        }
        return config
      },
      (error) => Promise.reject(error)
    )

    // 响应拦截器
    this.instance.interceptors.response.use(
      (response: AxiosResponse) => {
        const res = response.data
        // 检查是否是包装格式的响应
        if (res && typeof res === 'object' && 'code' in res) {
          if (res.code === 200) {
            // 成功响应，返回数据
            return res.data
          } else {
            // 错误响应，显示错误信息
            const errorMessage = res.message || '请求失败'
            showToast(errorMessage)
            // 401错误处理（未授权）
            if (res.code === 401) {
              const userStore = useUserStore()
              userStore.logout()
              window.location.href = '/login'
            }
            return Promise.reject(new Error(errorMessage))
          }
        } else {
          // 直接返回数据（后端没有使用包装格式）
          return res
        }
      },
      (error) => {
        // 处理HTTP错误
        if (error.response) {
          // 服务器返回了错误响应
          const res = error.response.data
          if (res && res.message) {
            showToast(res.message)
          } else {
            showToast(`请求失败: ${error.response.status}`)
          }
        } else if (error.request) {
          // 请求已发送但没有收到响应
          showToast('网络错误，请检查网络连接')
        } else {
          // 请求配置出错
          showToast('请求错误，请稍后重试')
        }
        return Promise.reject(error)
      }
    )
  }

  /**
   * 带重试机制的请求方法
   * @template T - 响应数据类型
   * @param config - Axios请求配置
   * @returns 响应数据
   */
  private async requestWithRetry<T = any>(config: AxiosRequestConfig): Promise<T> {
    const maxRetries = this.config.retryCount ?? 0;
    const retryDelay = this.config.retryDelay ?? 1000;
    let lastError: unknown;

    for (let i = 0; i <= maxRetries; i++) { // 使用 <= 让 retryCount=0 时至少执行一次
      try {
        const response = await this.instance.request<T>(config);
        return response as T;
      } catch (error) {
        lastError = error;

        // 判断是否为可重试的网络错误（无响应且非超时）
        const isNetworkError = (err: any): err is AxiosError =>
          err.isAxiosError && !err.response && err.code !== 'ECONNABORTED';

        if (!isNetworkError(error)) {
          // 非网络错误（如业务错误 4xx/5xx），不重试
          break;
        }

        // 如果是最后一次尝试，则不再延迟，直接抛出
        if (i === maxRetries) break;

        console.warn(`请求失败，正在进行第 ${i + 1} 次重试，错误信息：${(error as Error).message}`);
        await new Promise(resolve => setTimeout(resolve, retryDelay));
      }
    }
    if (lastError) {
      throw lastError;
    } else {
      throw new Error('请求失败');
    }
  }

  /**
   * GET请求
   * @template T - 响应数据类型
   * @param url - 请求URL
   * @param params - URL参数
   * @param config - 额外配置
   * @returns 响应数据
   */
  get<T = any>(url: string, params?: any, config?: AxiosRequestConfig): Promise<T> {
    return this.requestWithRetry<T>({
      method: 'get',
      url,
      params,
      ...config
    })
  }

  /**
   * POST请求
   * @template T - 响应数据类型
   * @param url - 请求URL
   * @param data - 请求数据
   * @param config - 额外配置
   * @returns 响应数据
   */
  post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return this.requestWithRetry<T>({
      method: 'post',
      url,
      data,
      ...config
    })
  }

  /**
   * PUT请求
   * @template T - 响应数据类型
   * @param url - 请求URL
   * @param data - 请求数据
   * @param config - 额外配置
   * @returns 响应数据
   */
  put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return this.requestWithRetry<T>({
      method: 'put',
      url,
      data,
      ...config
    })
  }

  /**
   * DELETE请求
   * @template T - 响应数据类型
   * @param url - 请求URL
   * @param config - 额外配置
   * @returns 响应数据
   */
  delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return this.requestWithRetry<T>({
      method: 'delete',
      url,
      ...config
    })
  }

  /**
   * 上传文件
   * @template T - 响应数据类型
   * @param url - 请求URL
   * @param formData - 表单数据
   * @param config - 额外配置
   * @returns 响应数据
   */
  upload<T = any>(url: string, formData: FormData, config?: AxiosRequestConfig): Promise<T> {
    return this.requestWithRetry<T>({
      method: 'post',
      url,
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data',
        ...config?.headers
      },
      ...config
    })
  }

  /**
   * 获取Axios实例
   * @returns Axios实例
   */
  getInstance(): AxiosInstance {
    return this.instance
  }
}

// 创建默认API服务实例
export const apiService = new ApiService()
export default apiService