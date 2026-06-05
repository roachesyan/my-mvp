/**
 * Vue 3 API Service 模板 (TypeScript)
 *
 * 使用说明：
 * 1. 复制此模板到 src/api/ 或 src/services/ 目录
 * 2. 将 EntityName 替换为实际实体名
 * 3. 在同目录创建 model.d.ts 或在 types/ 中定义类型
 * 4. 确认 API 路径与后端 Controller 一致
 */

import { get, post, put, del } from '@/utils/http'
import type {
  EntityNameItem,
  CreateEntityNameDTO,
  UpdateEntityNameDTO,
  PageResult,
} from './model'

/** API 路径常量 */
const BASE_URL = '/api/entity-names'

export const EntityNameService = {
  /** 分页查询列表 */
  async list(page: number, size: number, keyword?: string): Promise<PageResult<EntityNameItem>> {
    const params: Record<string, string | number> = { page, size }
    if (keyword) {
      params.keyword = keyword
    }
    return get<PageResult<EntityNameItem>>(BASE_URL, params)
  },

  /** 根据 ID 查询详情 */
  async getById(id: number): Promise<EntityNameItem> {
    return get<EntityNameItem>(`${BASE_URL}/${id}`)
  },

  /** 创建 */
  async create(dto: CreateEntityNameDTO): Promise<EntityNameItem> {
    return post<EntityNameItem>(BASE_URL, dto)
  },

  /** 更新 */
  async update(id: number, dto: UpdateEntityNameDTO): Promise<EntityNameItem> {
    return put<EntityNameItem>(`${BASE_URL}/${id}`, dto)
  },

  /** 删除 */
  async remove(id: number): Promise<void> {
    return del(`${BASE_URL}/${id}`)
  },
}
