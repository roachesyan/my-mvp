/**
 * Controller 模板
 *
 * 使用说明：
 * 1. 复制此模板到 controller/ 目录
 * 2. 将 EntityName 替换为实际实体名
 * 3. 确认 API 路径符合 RESTful 规范
 * 4. 添加 Swagger 注解
 */

package com.example.controller;

import com.example.dto.CreateEntityNameDTO;
import com.example.dto.UpdateEntityNameDTO;
import com.example.service.EntityNameService;
import com.example.vo.EntityNameVO;
import com.example.common.ApiResponse;
import com.example.common.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/entity-names")
@RequiredArgsConstructor
@Tag(name = "EntityName管理", description = "EntityName CRUD 接口")
public class EntityNameController {

    private final EntityNameService entityNameService;

    @GetMapping
    @Operation(summary = "获取列表")
    public ApiResponse<PageResult<EntityNameVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(entityNameService.listEntityNames(page, size, keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取详情")
    public ApiResponse<EntityNameVO> get(@PathVariable Long id) {
        return ApiResponse.success(entityNameService.getEntityName(id));
    }

    @PostMapping
    @Operation(summary = "创建")
    public ApiResponse<EntityNameVO> create(@Valid @RequestBody CreateEntityNameDTO dto) {
        return ApiResponse.success(entityNameService.createEntityName(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新")
    public ApiResponse<EntityNameVO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEntityNameDTO dto) {
        return ApiResponse.success(entityNameService.updateEntityName(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        entityNameService.deleteEntityName(id);
        return ApiResponse.success(null);
    }
}
