#!/usr/bin/env bash
# =============================================================
# TypeScript 类型检查工具
#
# 对前端项目运行 tsc --noEmit 进行类型检查。
# 用法:
#   ./tools/typecheck.sh
#
# 退出码:
#   0 - 类型检查通过
#   1 - 存在类型错误
#   2 - 配置或环境错误
# =============================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
FRONTEND_DIR="$SCRIPT_DIR/frontend"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
NC='\033[0m'

# 检查前端目录
if [[ ! -d "$FRONTEND_DIR" ]]; then
    echo -e "${RED}[ERROR]${NC} 前端目录不存在: $FRONTEND_DIR" >&2
    exit 2
fi

# 检查 tsconfig.json
if [[ ! -f "$FRONTEND_DIR/tsconfig.json" ]]; then
    echo -e "${RED}[ERROR]${NC} 未找到 tsconfig.json" >&2
    exit 2
fi

# 检查 node_modules
if [[ ! -d "$FRONTEND_DIR/node_modules" ]]; then
    echo -e "${YELLOW}[WARN]${NC} node_modules 未安装，正在执行 pnpm install..."
    (cd "$FRONTEND_DIR" && pnpm install --frozen-lockfile 2>/dev/null || pnpm install)
fi

echo -e "${GREEN}[INFO]${NC} 运行 TypeScript 类型检查..."

cd "$FRONTEND_DIR"

TSC_EXIT=0
npx tsc --noEmit 2>&1 || TSC_EXIT=$?

if [[ $TSC_EXIT -eq 0 ]]; then
    echo -e "\n${GREEN}✓ TypeScript 类型检查通过${NC}"
else
    echo -e "\n${RED}✗ TypeScript 类型检查未通过${NC}" >&2
    exit 1
fi
