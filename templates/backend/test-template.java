/**
 * Java 测试模板 (JUnit 5 + Mockito + AssertJ)
 *
 * 使用说明：
 * 1. 复制此模板到 src/test/java 对应包路径
 * 2. 将 EntityName 替换为实际名称
 * 3. 使用 AAA 模式 (Given/When/Then)
 * 4. 测试方法命名: shouldXxxWhenYyy
 * 5. @DisplayName 使用中文描述
 */

package com.example.service;

import com.example.dto.CreateEntityNameDTO;
import com.example.dto.UpdateEntityNameDTO;
import com.example.entity.EntityName;
import com.example.mapper.EntityNameMapper;
import com.example.service.impl.EntityNameServiceImpl;
import com.example.vo.EntityNameVO;
import com.example.common.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EntityName Service 测试")
class EntityNameServiceTest {

    @Mock
    private EntityNameMapper entityNameMapper;

    @InjectMocks
    private EntityNameServiceImpl entityNameService;

    @Test
    @DisplayName("当ID存在时应该返回对应实体")
    void shouldReturnEntityWhenIdExists() {
        // Given
        Long id = 1L;
        EntityName entity = EntityName.builder().id(id).build();
        when(entityNameMapper.selectById(id)).thenReturn(entity);

        // When
        EntityNameVO result = entityNameService.getEntityName(id);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(id);
        verify(entityNameMapper).selectById(id);
    }

    @Test
    @DisplayName("当ID不存在时应该抛出异常")
    void shouldThrowExceptionWhenIdNotExists() {
        // Given
        Long id = 999L;
        when(entityNameMapper.selectById(id)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> entityNameService.getEntityName(id))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("当创建DTO合法时应该成功创建")
    void shouldCreateWhenDtoIsValid() {
        // Given
        CreateEntityNameDTO dto = new CreateEntityNameDTO(/* fields */);
        when(entityNameMapper.insert(any(EntityName.class))).thenReturn(1);

        // When
        EntityNameVO result = entityNameService.createEntityName(dto);

        // Then
        assertThat(result).isNotNull();
        verify(entityNameMapper).insert(argThat(entity ->
                entity != null
        ));
    }

    @Test
    @DisplayName("当更新时应该修改对应字段")
    void shouldUpdateFieldsWhenUpdating() {
        // Given
        Long id = 1L;
        EntityName existing = EntityName.builder().id(id).build();
        UpdateEntityNameDTO dto = new UpdateEntityNameDTO(/* fields */);
        when(entityNameMapper.selectById(id)).thenReturn(existing);
        when(entityNameMapper.updateById(any(EntityName.class))).thenReturn(1);

        // When
        EntityNameVO result = entityNameService.updateEntityName(id, dto);

        // Then
        assertThat(result).isNotNull();
        verify(entityNameMapper).updateById(any(EntityName.class));
    }

    @Test
    @DisplayName("当删除时应该调用deleteById")
    void shouldCallDeleteByIdWhenDeleting() {
        // Given
        Long id = 1L;
        EntityName entity = EntityName.builder().id(id).build();
        when(entityNameMapper.selectById(id)).thenReturn(entity);
        when(entityNameMapper.deleteById(id)).thenReturn(1);

        // When
        entityNameService.deleteEntityName(id);

        // Then
        verify(entityNameMapper).deleteById(id);
    }
}
