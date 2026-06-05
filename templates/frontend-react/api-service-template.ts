/**
 * API Service 模板
 *
 * 使用说明：
 * 1. 复制此模板到 src/services/ 目录
 * 2. 将 EntityName 替换为实际实体名
 * 3. 在 src/types/ 中定义对应的类型
 * 4. 确认 API 路径与后端 Controller 一致
 */

import api from './api';
import type {
  EntityNameItem,
  CreateEntityNameDTO,
  UpdateEntityNameDTO,
  PageResult,
} from '@/types/entityName';

const BASE_URL = '/api/entity-names';

export const EntityNameService = {
  /** 分页查询列表 */
  async list(page: number, size: number, keyword?: string): Promise<PageResult<EntityNameItem>> {
    const params: Record<string, string | number> = { page, size };
    if (keyword) {
      params.keyword = keyword;
    }
    const { data } = await api.get(BASE_URL, { params });
    return data;
  },

  /** 根据 ID 查询详情 */
  async getById(id: number): Promise<EntityNameItem> {
    const { data } = await api.get(`${BASE_URL}/${id}`);
    return data;
  },

  /** 创建 */
  async create(dto: CreateEntityNameDTO): Promise<EntityNameItem> {
    const { data } = await api.post(BASE_URL, dto);
    return data;
  },

  /** 更新 */
  async update(id: number, dto: UpdateEntityNameDTO): Promise<EntityNameItem> {
    const { data } = await api.put(`${BASE_URL}/${id}`, dto);
    return data;
  },

  /** 删除 */
  async delete(id: number): Promise<void> {
    await api.delete(`${BASE_URL}/${id}`);
  },
};
