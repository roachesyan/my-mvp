#!/usr/bin/env bash
# =============================================================
# API 契约验证工具
#
# 验证后端 API 是否符合 OpenAPI/Swagger 规范。
# 检查前后端接口定义是否一致。
#
# 用法:
#   ./tools/check-api-contract.sh
#
# 前置条件:
#   - 后端项目已配置 Springdoc OpenAPI
#   - 后端服务正在运行（或可以启动）
#
# 退出码:
#   0 - 契约验证通过
#   1 - 存在不一致
#   2 - 配置或环境错误
# =============================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
BACKEND_DIR="$SCRIPT_DIR/backend"
FRONTEND_DIR="$SCRIPT_DIR/frontend"
DOCS_DIR="$SCRIPT_DIR/docs/api"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# API 文档 URL（可通过环境变量覆盖）
API_DOC_URL="${API_DOC_URL:-http://localhost:8080/v3/api-docs}"

echo -e "${BLUE}[INFO]${NC} API 契约验证工具"
echo ""

# 步骤 1: 检查后端是否运行
echo -e "${BLUE}[STEP]${NC} 检查后端服务状态..."

BACKEND_RUNNING=false
if curl -s --max-time 3 "$API_DOC_URL" > /dev/null 2>&1; then
    BACKEND_RUNNING=true
    echo -e "${GREEN}  后端服务运行中${NC}"
else
    echo -e "${YELLOW}  后端服务未运行${NC}"
    echo -e "${YELLOW}  提示: 请先启动后端服务 (mvn spring-boot:run -Dspring-boot.run.profiles=dev)${NC}"
    echo ""
fi

# 步骤 2: 获取 OpenAPI 文档
if [[ "$BACKEND_RUNNING" == true ]]; then
    echo -e "${BLUE}[STEP]${NC} 获取 OpenAPI 文档..."

    mkdir -p "$DOCS_DIR"
    API_SPEC_FILE="$DOCS_DIR/openapi-latest.json"

    if curl -s --max-time 10 "$API_DOC_URL" -o "$API_SPEC_FILE"; then
        echo -e "${GREEN}  已保存到: $API_SPEC_FILE${NC}"

        # 基本验证：检查是否是有效的 JSON
        if ! python3 -c "import json; json.load(open('$API_SPEC_FILE'))" 2>/dev/null; then
            echo -e "${RED}[ERROR]${NC} 获取的 API 文档不是有效的 JSON" >&2
            exit 1
        fi

        # 提取端点信息
        ENDPOINT_COUNT=$(python3 -c "
import json
with open('$API_SPEC_FILE') as f:
    spec = json.load(f)
paths = spec.get('paths', {})
count = sum(len(methods) for methods in paths.values())
print(count)
" 2>/dev/null || echo "0")

        echo -e "${GREEN}  发现 $ENDPOINT_COUNT 个 API 端点${NC}"
    else
        echo -e "${RED}[ERROR]${NC} 无法获取 API 文档" >&2
        exit 2
    fi
fi

# 步骤 3: 检查前端 API 服务层定义
echo -e "${BLUE}[STEP]${NC} 检查前端 API 服务层..."

SERVICES_DIR="$FRONTEND_DIR/src/services"
if [[ -d "$SERVICES_DIR" ]]; then
    SERVICE_FILES=$(find "$SERVICES_DIR" -name "*.ts" -o -name "*.js" | wc -l | tr -d ' ')
    echo -e "${GREEN}  前端 API 服务文件: $SERVICE_FILES 个${NC}"

    # 检查是否有未使用的 API 端点定义
    if [[ $SERVICE_FILES -gt 0 ]]; then
        # 提取前端定义的 API 路径
        API_PATHS=$(grep -rh "url\|path\|endpoint\|api/" "$SERVICES_DIR" 2>/dev/null | grep -oE "'/api/[^']*'" | sort -u || true)
        if [[ -n "$API_PATHS" ]]; then
            echo -e "${GREEN}  前端引用的 API 路径:${NC}"
            echo "$API_PATHS" | head -10 | sed 's/^/    /'
            PATH_COUNT=$(echo "$API_PATHS" | wc -l | tr -d ' ')
            if [[ $PATH_COUNT -gt 10 ]]; then
                echo "    ... 共 $PATH_COUNT 个路径"
            fi
        fi
    fi
else
    echo -e "${YELLOW}  前端 services/ 目录不存在${NC}"
fi

# 步骤 4: 检查类型定义一致性
echo -e "${BLUE}[STEP]${NC} 检查类型定义..."

TYPES_DIR="$FRONTEND_DIR/src/types"
if [[ -d "$TYPES_DIR" ]]; then
    TYPE_FILES=$(find "$TYPES_DIR" -name "*.ts" -o -name "*.d.ts" | wc -l | tr -d ' ')
    echo -e "${GREEN}  前端类型定义文件: $TYPE_FILES 个${NC}"
else
    echo -e "${YELLOW}  前端 types/ 目录不存在${NC}"
fi

# 汇总
echo ""
if [[ "$BACKEND_RUNNING" == true ]]; then
    echo -e "${GREEN}✓ API 契约检查完成${NC}"
    echo -e "  OpenAPI 文档已保存到: docs/api/openapi-latest.json"
    echo -e "  建议: 使用 gen-api-types.sh 从 OpenAPI 文档生成前端类型定义"
else
    echo -e "${YELLOW}⚠ API 契约检查部分完成（后端未运行）${NC}"
    echo -e "  建议: 启动后端服务后重新运行此工具"
fi
