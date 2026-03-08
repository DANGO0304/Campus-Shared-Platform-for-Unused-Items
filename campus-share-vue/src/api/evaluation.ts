import apiService from './request'

export interface EvaluationCreateRequest {
  orderId: number
  rating: number
  content?: string
}

export interface EvaluationResponse {
  id: number
  orderId: number
  evaluatorId: number
  evaluatedId: number
  rating: number
  content?: string
  createTime: string
}

export const createEvaluation = (data: EvaluationCreateRequest) => {
  return apiService.post<void>('/evaluations', data)
}

export const getMyEvaluation = (orderId: number) => {
  return apiService.get<EvaluationResponse>(`/evaluations/order/${orderId}/self`)
}