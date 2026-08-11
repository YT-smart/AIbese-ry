import request from '@/config/axios'

export interface PlatformAppVO {
  id?: number
  appKey: string
  name: string
  payAppKey?: string
  walletScope: number
  unitName: string
  status: number
  remark?: string
  createTime?: Date
}

export interface PlatformPlanVO {
  id?: number
  appId: number
  appName?: string
  code: string
  name: string
  planType: string
  unitAmount: number
  price: number
  originalPrice?: number
  validDays?: number
  features: string[]
  sort: number
  status: number
  createTime?: Date
}

export interface PlatformModelRouteVO {
  id?: number
  appId: number
  appName?: string
  sceneCode: string
  primaryModelId: number
  fallbackModelIds: number[]
  unitCost: number
  systemPrompt?: string
  status: number
  remark?: string
  createTime?: Date
}

export const getAppPage = (params: PageParam & any) =>
  request.get({ url: '/platform/app/page', params })
export const getAppList = (): Promise<PlatformAppVO[]> => request.get({ url: '/platform/app/list' })
export const getApp = (id: number): Promise<PlatformAppVO> =>
  request.get({ url: `/platform/app/get?id=${id}` })
export const createApp = (data: PlatformAppVO) =>
  request.post({ url: '/platform/app/create', data })
export const updateApp = (data: PlatformAppVO) => request.put({ url: '/platform/app/update', data })
export const deleteApp = (id: number) => request.delete({ url: `/platform/app/delete?id=${id}` })

export const getPlanPage = (params: PageParam & any) =>
  request.get({ url: '/platform/plan/page', params })
export const getPlan = (id: number): Promise<PlatformPlanVO> =>
  request.get({ url: `/platform/plan/get?id=${id}` })
export const createPlan = (data: PlatformPlanVO) =>
  request.post({ url: '/platform/plan/create', data })
export const updatePlan = (data: PlatformPlanVO) =>
  request.put({ url: '/platform/plan/update', data })
export const deletePlan = (id: number) => request.delete({ url: `/platform/plan/delete?id=${id}` })

export const getAppUserPage = (params: PageParam & any) =>
  request.get({ url: '/platform/app-user/page', params })
export const getWalletAccountPage = (params: PageParam & any) =>
  request.get({ url: '/platform/wallet/account-page', params })
export const getWalletLedgerPage = (params: PageParam & any) =>
  request.get({ url: '/platform/wallet/ledger-page', params })
export const adjustWallet = (data: any) => request.put({ url: '/platform/wallet/adjust', data })
export const getUsagePage = (params: PageParam & any) =>
  request.get({ url: '/platform/usage/page', params })
export const getOrderPage = (params: PageParam & any) =>
  request.get({ url: '/platform/order/page', params })

export const getModelRoutePage = (params: PageParam & any) =>
  request.get({ url: '/platform/model-route/page', params })
export const getModelRoute = (id: number): Promise<PlatformModelRouteVO> =>
  request.get({ url: `/platform/model-route/get?id=${id}` })
export const createModelRoute = (data: PlatformModelRouteVO) =>
  request.post({ url: '/platform/model-route/create', data })
export const updateModelRoute = (data: PlatformModelRouteVO) =>
  request.put({ url: '/platform/model-route/update', data })
export const deleteModelRoute = (id: number) =>
  request.delete({ url: `/platform/model-route/delete?id=${id}` })
