/**
 * Service 实现类模板
 *
 * 使用说明：
 * 1. 复制此模板到 service/impl/ 目录
 * 2. 将 EntityName 替换为实际实体名
 * 3. 实现业务逻辑
 * 4. 添加事务注解
 */

package com.example.service.impl;

import com.example.dto.CreateEntityNameDTO;
import com.example.dto.UpdateEntityNameDTO;
import com.example.entity.EntityName;
import com.example.mapper.EntityNameMapper;
import com.example.service.EntityNameService;
import com.example.vo.EntityNameVO;
import com.example.common.PageResult;
import com.example.common.BusinessException;
import com.example.common.ErrorCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EntityNameServiceImpl implements EntityNameService {

    private final EntityNameMapper entityNameMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResult<EntityNameVO> listEntityNames(int page, int size, String keyword) {
        Page<EntityName> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<EntityName> wrapper = new LambdaQueryWrapper<>();
        // TODO: 添加查询条件
        Page<EntityName> result = entityNameMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result, EntityNameVO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public EntityNameVO getEntityName(Long id) {
        EntityName entity = entityNameMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        return EntityNameVO.from(entity);
    }

    @Override
    @Transactional
    public EntityNameVO createEntityName(CreateEntityNameDTO dto) {
        // TODO: 业务校验
        EntityName entity = EntityName.builder()
                // .field(dto.getField())
                .build();
        entityNameMapper.insert(entity);
        return EntityNameVO.from(entity);
    }

    @Override
    @Transactional
    public EntityNameVO updateEntityName(Long id, UpdateEntityNameDTO dto) {
        EntityName entity = entityNameMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        // TODO: 更新字段
        entityNameMapper.updateById(entity);
        return EntityNameVO.from(entity);
    }

    @Override
    @Transactional
    public void deleteEntityName(Long id) {
        EntityName entity = entityNameMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        }
        entityNameMapper.deleteById(id);
    }
}
