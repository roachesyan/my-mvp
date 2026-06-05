/**
 * 前端测试模板 (Jest + React Testing Library)
 *
 * 使用说明：
 * 1. 复制此模板到对应组件/服务的 __tests__/ 目录
 * 2. 将 EntityName 替换为实际名称
 * 3. 使用 AAA 模式 (Given/When/Then)
 */

import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import '@testing-library/jest-dom';

// 被测组件或服务
// import { EntityNameService } from '@/services/entityNameService';
// import EntityNamePage from '@/pages/entityName/EntityNamePage';

describe('EntityName', () => {
  describe('Service', () => {
    it('should return list when API succeeds', async () => {
      // Given: 准备模拟数据
      // const mockData = { items: [...], total: 10, page: 1, size: 10 };
      // jest.spyOn(api, 'get').mockResolvedValue({ data: mockData });

      // When: 调用服务方法
      // const result = await EntityNameService.list(1, 10);

      // Then: 验证结果
      // expect(result.items).toHaveLength(mockData.items.length);
      // expect(api.get).toHaveBeenCalledWith('/api/entity-names', { params: { page: 1, size: 10 } });
    });

    it('should throw error when API fails', async () => {
      // Given
      // jest.spyOn(api, 'get').mockRejectedValue(new Error('Network Error'));

      // When & Then
      // await expect(EntityNameService.list(1, 10)).rejects.toThrow('Network Error');
    });
  });

  describe('Component', () => {
    it('should render table with data', async () => {
      // Given
      // jest.spyOn(EntityNameService, 'list').mockResolvedValue(mockData);

      // When
      // render(<EntityNamePage />);

      // Then
      // await waitFor(() => {
      //   expect(screen.getByText('预期文本')).toBeInTheDocument();
      // });
    });

    it('should show create modal when add button clicked', async () => {
      // Given
      // render(<EntityNamePage />);

      // When
      // const addButton = screen.getByRole('button', { name: /新增/i });
      // await userEvent.click(addButton);

      // Then
      // expect(screen.getByText('新增')).toBeInTheDocument();
    });
  });
});
