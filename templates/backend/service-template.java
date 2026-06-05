/**
 * Service 接口模板
 *
 * 使用说明：
 * 1. 复制此模板到 service/ 目录
 * 2. 将 EntityName 替换为实际实体名
 * 3. 根据业务需求增减方法
 */

package com.example.service;

import com.example.dto.CreateEntityNameDTO;
import com.example.dto.UpdateEntityNameDTO;
import com.example.vo.EntityNameVO;
import com.example.common.PageResult;

public interface EntityNameService {

    /**
     * 分页查询列表
     */
    PageResult<EntityNameVO> listEntityNames(int page, int size, String keyword);

    /**
     * 根据 ID 查询详情
     */
    EntityNameVO getEntityName(Long id);

    /**
     * 创建
     */
    EntityNameVO createEntityName(CreateEntityNameDTO dto);

    /**
     * 更新
     */
    EntityNameVO updateEntityName(Long id, UpdateEntityNameDTO dto);

    /**
     * 删除（软删除）
     */
    void deleteEntityName(Long id);
}
