# my-mvp

## 项目说明

基于 etp-ai-base-mvp 脚手架创建的项目。

## 技术栈

- 后端: Spring Boot 3.x + MyBatis-Plus + MySQL 8.4
- 前端: React 18 + TypeScript + Ant Design 5 + Vite

## 快速开始

### 环境要求

- JDK 17+
- Node.js 24+
- pnpm 9+
- Docker (用于 MySQL 8.4)

### 启动步骤

```bash
# 1. 启动数据库
docker compose up -d mysql

# 2. 启动后端
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 3. 启动前端
cd frontend
pnpm install
pnpm dev
```

### 管理命令

```bash
docker compose up -d mysql   # 启动 MySQL 8.4
docker compose down                # 停止服务
```

## 开发规范

参见 CLAUDE.md
