/**
 * Vue 3 API 类型定义模板 (TypeScript)
 *
 * 使用说明：
 * 1. 复制此模板到 src/api/{模块}/model.d.ts 或 src/types/ 目录
 * 2. 将 EntityName 替换为实际实体名
 * 3. 定义请求和响应的类型
 */

// ===== 通用类型 =====

/** 统一分页参数 */
export interface PageParams {
  page: number
  size: number
  keyword?: string
}

/** 分页结果 */
export interface PageResult<T> {
  items: T[]
  total: number
  page: number
  size: number
  totalPages: number
}

/** API 统一响应 */
export interface ApiResponse<T> {
  success: boolean
  data: T
  message: string
  timestamp: string
}

// ===== 响应 VO =====

/** 列表项 VO */
export interface EntityNameVO {
  id: number
  name: string
  status: number
  createdAt: string
  updatedAt: string
}

/** 详情 VO（包含更多字段） */
export interface EntityNameDetailVO extends EntityNameVO {
  createdBy: string
  updatedBy: string
  description?: string
}

// ===== 请求 DTO =====

/** 创建请求 */
export interface CreateEntityNameRequest {
  name: string
  description?: string
}

/** 更新请求 */
export interface UpdateEntityNameRequest {
  name?: string
  description?: string
  status?: number
}

/** 查询请求（继承分页参数） */
export interface QueryEntityNameRequest extends PageParams {
  status?: number
  name?: string
}

// ===== 枚举/常量 =====
export const ENTITY_STATUS = {
  DISABLED: 0,
  ENABLED: 1,
} as const

export type EntityStatus = (typeof ENTITY_STATUS)[keyof typeof ENTITY_STATUS]
