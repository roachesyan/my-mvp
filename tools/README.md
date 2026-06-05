# Tools - Claude Code Harness 工具集

辅助 Claude Code 执行开发任务的 bash 脚本工具集。这些脚本让 Claude 在 hooks 或开发过程中可以直接调用，提升自动化能力。

## 工具列表

| 脚本 | 用途 | 优先级 |
|------|------|--------|
| `lint-frontend.sh` | 对指定前端文件/目录运行 ESLint | 高 |
| `typecheck.sh` | 运行 TypeScript 类型检查 | 高 |
| `test-affected.sh` | 只跑受影响的测试（基于 git diff） | 高 |
| `build-check.sh` | 前后端联合构建验证 | 中 |
| `gen-api-types.sh` | 从 OpenAPI 文档生成前端 TypeScript 类型 | 中 |
| `db-migrate-check.sh` | 检查 Flyway 迁移脚本命名和语法 | 中 |
| `check-api-contract.sh` | 验证后端 API 是否符合 OpenAPI spec | 中 |
| `security-scan.sh` | 依赖漏洞扫描 | 低 |
| `docker-health.sh` | 检查 Docker 服务健康状态 | 低 |

## 使用方式

```bash
# 前端 lint
./tools/lint-frontend.sh
./tools/lint-frontend.sh src/pages/Home.tsx

# TypeScript 类型检查
./tools/typecheck.sh

# 只跑受影响的测试
./tools/test-affected.sh          # 对比未提交变更
./tools/test-affected.sh main     # 对比 main 分支

# 联合构建验证
./tools/build-check.sh            # 前后端都检查
./tools/build-check.sh frontend   # 仅前端

# 从 OpenAPI 生成类型
./tools/gen-api-types.sh                        # 从运行中的后端
./tools/gen-api-types.sh docs/api/openapi.json  # 从本地文件

# 数据库迁移检查
./tools/db-migrate-check.sh

# API 契约验证
./tools/check-api-contract.sh

# 安全扫描
./tools/security-scan.sh

# Docker 健康检查
./tools/docker-health.sh
./tools/docker-health.sh --wait   # 等待服务就绪
```

## 设计原则

1. **可验证性** — 让 Claude 能自动验证自己的工作
2. **单一职责** — 每个脚本只做一件事
3. **退出码规范** — 0=通过, 1=失败, 2=配置错误
4. **无副作用** — 检查类工具不修改代码（gen-api-types 除外）
5. **渐进式** — 可单独使用，也可组合到 hooks 中
