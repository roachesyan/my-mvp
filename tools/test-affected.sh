#!/usr/bin/env bash
# =============================================================
# 受影响测试运行工具
#
# 基于 git diff 检测变更的文件，只运行相关的测试。
# 用法:
#   ./tools/test-affected.sh              # 对比 HEAD（未提交的变更）
#   ./tools/test-affected.sh main         # 对比 main 分支
#   ./tools/test-affected.sh HEAD~3       # 对比最近 3 次提交
#
# 退出码:
#   0 - 测试通过或无需运行测试
#   1 - 测试失败
#   2 - 配置或环境错误
# =============================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
FRONTEND_DIR="$SCRIPT_DIR/frontend"
BACKEND_DIR="$SCRIPT_DIR/backend"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 对比基准（默认 HEAD，即未提交的变更）
BASE_REF="${1:-HEAD}"

echo -e "${BLUE}[INFO]${NC} 检测变更文件（对比: $BASE_REF）..."

cd "$SCRIPT_DIR"

# 获取变更文件列表
if [[ "$BASE_REF" == "HEAD" ]]; then
    # 未提交的变更（staged + unstaged）
    CHANGED_FILES=$(git diff --name-only HEAD 2>/dev/null || git diff --name-only)
    # 加上未跟踪的文件
    CHANGED_FILES="$CHANGED_FILES"$'\n'"$(git ls-files --others --exclude-standard)"
else
    CHANGED_FILES=$(git diff --name-only "$BASE_REF"...HEAD 2>/dev/null || git diff --name-only "$BASE_REF")
fi

# 去空行
CHANGED_FILES=$(echo "$CHANGED_FILES" | grep -v '^$' | sort -u)

if [[ -z "$CHANGED_FILES" ]]; then
    echo -e "${GREEN}✓ 无变更文件，跳过测试${NC}"
    exit 0
fi

echo -e "${BLUE}[INFO]${NC} 变更文件:"
echo "$CHANGED_FILES" | head -20 | sed 's/^/  /'
TOTAL_FILES=$(echo "$CHANGED_FILES" | wc -l | tr -d ' ')
if [[ $TOTAL_FILES -gt 20 ]]; then
    echo "  ... 共 $TOTAL_FILES 个文件"
fi

# 判断是否有前端变更
FRONTEND_CHANGED=$(echo "$CHANGED_FILES" | grep -c "^frontend/" || true)
# 判断是否有后端变更
BACKEND_CHANGED=$(echo "$CHANGED_FILES" | grep -c "^backend/" || true)

TEST_FAILED=false

# 前端测试
if [[ $FRONTEND_CHANGED -gt 0 ]]; then
    echo -e "\n${BLUE}[STEP]${NC} 运行前端测试..."

    if [[ ! -d "$FRONTEND_DIR/node_modules" ]]; then
        echo -e "${YELLOW}[WARN]${NC} node_modules 未安装，正在执行 pnpm install..."
        (cd "$FRONTEND_DIR" && pnpm install --frozen-lockfile 2>/dev/null || pnpm install)
    fi

    # 提取前端变更的源文件（非测试文件）
    FRONTEND_SRC_FILES=$(echo "$CHANGED_FILES" | grep "^frontend/src/" | grep -v '\.\(test\|spec\)\.' || true)

    if [[ -n "$FRONTEND_SRC_FILES" ]]; then
        # 构建 --findRelatedTests 参数
        RELATED_ARGS=""
        while IFS= read -r file; do
            if [[ -f "$SCRIPT_DIR/$file" ]]; then
                RELATED_ARGS="$RELATED_ARGS $SCRIPT_DIR/$file"
            fi
        done <<< "$FRONTEND_SRC_FILES"

        if [[ -n "$RELATED_ARGS" ]]; then
            cd "$FRONTEND_DIR"
            if ! npx jest --findRelatedTests $RELATED_ARGS --passWithNoTests 2>&1; then
                TEST_FAILED=true
            fi
            cd "$SCRIPT_DIR"
        fi
    else
        echo -e "${GREEN}  无需运行前端测试（仅配置文件变更）${NC}"
    fi
else
    echo -e "${GREEN}[INFO]${NC} 前端无变更，跳过前端测试"
fi

# 后端测试
if [[ $BACKEND_CHANGED -gt 0 ]]; then
    echo -e "\n${BLUE}[STEP]${NC} 运行后端测试..."

    if [[ ! -f "$BACKEND_DIR/pom.xml" ]]; then
        echo -e "${YELLOW}[WARN]${NC} 未找到 pom.xml，跳过后端测试"
    else
        cd "$BACKEND_DIR"
        if ! mvn test -q -Dtest.skip.integration=true 2>&1; then
            TEST_FAILED=true
        fi
        cd "$SCRIPT_DIR"
    fi
else
    echo -e "${GREEN}[INFO]${NC} 后端无变更，跳过后端测试"
fi

# 结果汇总
echo ""
if [[ "$TEST_FAILED" == true ]]; then
    echo -e "${RED}✗ 部分测试未通过${NC}" >&2
    exit 1
else
    echo -e "${GREEN}✓ 所有受影响的测试通过${NC}"
    exit 0
fi
