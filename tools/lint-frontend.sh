#!/usr/bin/env bash
# =============================================================
# 前端 ESLint 检查工具
#
# 对指定的前端文件或目录运行 ESLint 检查。
# 用法:
#   ./tools/lint-frontend.sh [文件或目录...]
#   ./tools/lint-frontend.sh                    # 检查整个前端项目
#   ./tools/lint-frontend.sh src/pages/Home.tsx  # 检查单个文件
#
# 退出码:
#   0 - 检查通过
#   1 - 存在 lint 错误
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

# 检查前端目录是否存在
if [[ ! -d "$FRONTEND_DIR" ]]; then
    echo -e "${RED}[ERROR]${NC} 前端目录不存在: $FRONTEND_DIR" >&2
    exit 2
fi

# 检查 ESLint 配置是否存在
ESLINT_CONFIG_FOUND=false
for config in eslint.config.js eslint.config.mjs eslint.config.cjs eslint.config.ts .eslintrc .eslintrc.js .eslintrc.json; do
    if [[ -f "$FRONTEND_DIR/$config" ]]; then
        ESLINT_CONFIG_FOUND=true
        break
    fi
done

if [[ "$ESLINT_CONFIG_FOUND" == false ]]; then
    echo -e "${RED}[ERROR]${NC} 未找到 ESLint 配置文件" >&2
    exit 2
fi

# 检查 node_modules 是否安装
if [[ ! -d "$FRONTEND_DIR/node_modules" ]]; then
    echo -e "${YELLOW}[WARN]${NC} node_modules 未安装，正在执行 pnpm install..."
    (cd "$FRONTEND_DIR" && pnpm install --frozen-lockfile 2>/dev/null || pnpm install)
fi

# 确定检查目标
TARGETS=("$@")
if [[ ${#TARGETS[@]} -eq 0 ]]; then
    # 无参数时检查整个项目
    TARGETS=(".")
fi

echo -e "${GREEN}[INFO]${NC} 运行 ESLint 检查..."

cd "$FRONTEND_DIR"

LINT_EXIT=0
npx eslint "${TARGETS[@]}" \
    --report-unused-disable-directives \
    --max-warnings 0 \
    --format stylish || LINT_EXIT=$?

if [[ $LINT_EXIT -eq 0 ]]; then
    echo -e "\n${GREEN}✓ ESLint 检查通过${NC}"
else
    echo -e "\n${RED}✗ ESLint 检查未通过${NC}" >&2
    exit 1
fi
