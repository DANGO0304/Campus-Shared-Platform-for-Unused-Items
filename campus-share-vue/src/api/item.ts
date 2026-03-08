import apiService from './request'

export interface CategoryResponse {
  id: number
  name: string
  parentId?: number
  iconUrl?: string
  children?: CategoryResponse[]
}

export interface ItemCreateRequest {
  title: string
  categoryId: number
  description?: string
  rentalType: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'LONG_TERM'
  pricePerUnit: number
  deposit: number
  minRentalDays?: number
  maxRentalDays?: number
  location: string
  campusArea: 'HIGHER' | 'DINGHU'
  conditionLevel: 'NEW' | 'GOOD' | 'FAIR' | 'POOR'
  images: File[]
}

export interface ItemUpdateRequest {
  title?: string
  categoryId?: number
  description?: string
  rentalType?: string
  pricePerUnit?: number
  deposit?: number
  minRentalDays?: number
  maxRentalDays?: number
  location?: string
  campusArea?: string
  conditionLevel?: string
  newImages?: File[]
  deleteImageIds?: number[]
}

export interface ItemSimpleResponse {
  id: number
  title: string
  mainImage?: string
  pricePerUnit: number
  deposit: number
  rentalType: string
  location: string
  campusArea: string
  viewCount: number
  favoriteCount: number
  owner: any
  status: 'AVAILABLE' | 'RENTING' | 'OFF_SHELF'
  isVerified: boolean
  createTime: string
  description?: string
  category?: {
    name: string
  }
}

export interface ItemDetailResponse extends ItemSimpleResponse {
  description: string
  category: CategoryResponse
  minRentalDays?: number
  maxRentalDays?: number
  conditionLevel: string
  isVerified: boolean
  images: string[]
  isFavorited: boolean
  updateTime: string
}

export interface ItemSearchParams {
  keyword?: string
  categoryId?: number
  campusArea?: string
  rentalType?: string
  minPrice?: number
  maxPrice?: number
  sortBy?: string
  page?: number
  size?: number
}

export interface PageResponse<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export const getCategories = () => {
  return apiService.get<CategoryResponse[]>('/categories')
}

export const createItem = (data: ItemCreateRequest) => {
  const formData = new FormData()
  Object.entries(data).forEach(([key, value]) => {
    if (key === 'images') {
      (value as File[]).forEach(file => formData.append('images', file))
    } else {
      formData.append(key, String(value))
    }
  })
  return apiService.upload<ItemDetailResponse>('/items', formData)
}

export const updateItem = (itemId: number, data: ItemUpdateRequest) => {
  const formData = new FormData()
  Object.keys(data).forEach(key => {
    if (key === 'newImages') {
      data.newImages?.forEach(file => formData.append('newImages', file))
    } else if (key === 'deleteImageIds') {
      data.deleteImageIds?.forEach(id => formData.append('deleteImageIds', String(id)))
    } else if (data[key as keyof ItemUpdateRequest] !== undefined) {
      formData.append(key, String(data[key as keyof ItemUpdateRequest]))
    }
  })
  return apiService.upload<ItemDetailResponse>(`/items/${itemId}`, formData)
}

export const deleteItem = (itemId: number) => {
  return apiService.delete<void>(`/items/${itemId}`)
}

export const getItemDetail = (itemId: number) => {
  return apiService.get<ItemDetailResponse>(`/items/${itemId}`)
}

export const searchItems = (params: ItemSearchParams) => {
  return apiService.get<PageResponse<ItemSimpleResponse>>('/items/search', params)
}

export const getUserItems = (userId: number, page = 1, size = 10) => {
  return apiService.get<PageResponse<ItemSimpleResponse>>(`/items/user/${userId}`, { page, size })
}

export const favoriteItem = (itemId: number) => {
  return apiService.post<void>(`/items/${itemId}/favorite`)
}

export const unfavoriteItem = (itemId: number) => {
  return apiService.delete<void>(`/items/${itemId}/favorite`)
}

export const getUserFavorites = (page = 1, size = 10) => {
  return apiService.get<PageResponse<ItemSimpleResponse>>('/items/favorites/me', { page, size })
}

export const offShelfItem = (itemId: number) => {
  return apiService.put<void>(`/items/${itemId}/off-shelf`)
}

export const generateShareLink = (itemId: number) => {
  return apiService.post<void>(`/items/${itemId}/share`)
}

export const getSharedItem = (itemId: number) => {
  return apiService.get<void>(`/items/share/${itemId}`)
}