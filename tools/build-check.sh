#!/usr/bin/env bash
# =============================================================
# 前后端联合构建验证工具
#
# 验证前端和后端都能成功构建，用于大改动后的完整性检查。
# 用法:
#   ./tools/build-check.sh              # 检查前后端
#   ./tools/build-check.sh frontend     # 仅检查前端
#   ./tools/build-check.sh backend      # 仅检查后端
#
# 退出码:
#   0 - 构建通过
#   1 - 构建失败
#   2 - 配置错误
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

TARGET="${1:-all}"
BUILD_FAILED=false
START_TIME=$(date +%s)

echo -e "${BLUE}[INFO]${NC} 联合构建验证 (目标: $TARGET)"
echo ""

# 前端构建
build_frontend() {
    echo -e "${BLUE}[STEP]${NC} 前端构建..."

    if [[ ! -d "$FRONTEND_DIR" ]]; then
        echo -e "${RED}[ERROR]${NC} 前端目录不存在" >&2
        return 1
    fi

    if [[ ! -f "$FRONTEND_DIR/package.json" ]]; then
        echo -e "${YELLOW}[WARN]${NC} 未找到 package.json，跳过前端构建"
        return 0
    fi

    cd "$FRONTEND_DIR"

    # 安装依赖
    if [[ ! -d "node_modules" ]]; then
        echo -e "${YELLOW}  安装依赖...${NC}"
        pnpm install --frozen-lockfile 2>/dev/null || pnpm install
    fi

    # TypeScript 类型检查
    echo -e "${BLUE}  TypeScript 类型检查...${NC}"
    if ! npx tsc --noEmit 2>&1; then
        echo -e "${RED}  TypeScript 类型检查失败${NC}" >&2
        return 1
    fi
    echo -e "${GREEN}  ✓ TypeScript 类型检查通过${NC}"

    # Vite 构建
    echo -e "${BLUE}  Vite 构建...${NC}"
    if ! npx vite build 2>&1; then
        echo -e "${RED}  Vite 构建失败${NC}" >&2
        return 1
    fi
    echo -e "${GREEN}  ✓ Vite 构建通过${NC}"

    # 输出构建产物大小
    if [[ -d "dist" ]]; then
        DIST_SIZE=$(du -sh dist | cut -f1)
        echo -e "${GREEN}  构建产物大小: $DIST_SIZE${NC}"
        # 清理构建产物
        rm -rf dist
    fi

    cd "$SCRIPT_DIR"
    return 0
}

# 后端构建
build_backend() {
    echo -e "${BLUE}[STEP]${NC} 后端构建..."

    if [[ ! -d "$BACKEND_DIR" ]]; then
        echo -e "${RED}[ERROR]${NC} 后端目录不存在" >&2
        return 1
    fi

    if [[ ! -f "$BACKEND_DIR/pom.xml" ]]; then
        echo -e "${YELLOW}[WARN]${NC} 未找到 pom.xml，跳过后端构建"
        return 0
    fi

    cd "$BACKEND_DIR"

    # Maven 编译（跳过测试）
    echo -e "${BLUE}  Maven 编译...${NC}"
    if ! mvn compile -q -DskipTests 2>&1; then
        echo -e "${RED}  Maven 编译失败${NC}" >&2
        return 1
    fi
    echo -e "${GREEN}  ✓ Maven 编译通过${NC}"

    # Maven 打包（跳过测试）
    echo -e "${BLUE}  Maven 打包...${NC}"
    if ! mvn package -q -DskipTests 2>&1; then
        echo -e "${RED}  Maven 打包失败${NC}" >&2
        return 1
    fi
    echo -e "${GREEN}  ✓ Maven 打包通过${NC}"

    # 输出 JAR 大小
    JAR_FILE=$(find target -name "*.jar" -not -name "*-sources.jar" -not -name "*-javadoc.jar" 2>/dev/null | head -1)
    if [[ -n "$JAR_FILE" ]]; then
        JAR_SIZE=$(du -sh "$JAR_FILE" | cut -f1)
        echo -e "${GREEN}  JAR 大小: $JAR_SIZE${NC}"
    fi

    cd "$SCRIPT_DIR"
    return 0
}

# 执行构建
case "$TARGET" in
    frontend|fe|front)
        build_frontend || BUILD_FAILED=true
        ;;
    backend|be|back)
        build_backend || BUILD_FAILED=true
        ;;
    all|both)
        build_frontend || BUILD_FAILED=true
        echo ""
        build_backend || BUILD_FAILED=true
        ;;
    *)
        echo -e "${RED}[ERROR]${NC} 未知目标: $TARGET" >&2
        echo "  可选: all, frontend, backend"
        exit 2
        ;;
esac

# 汇总
END_TIME=$(date +%s)
DURATION=$((END_TIME - START_TIME))

echo ""
echo "========================================="
echo -e "  耗时: ${DURATION}s"
if [[ "$BUILD_FAILED" == true ]]; then
    echo -e "${RED}✗ 构建验证未通过${NC}"
    exit 1
else
    echo -e "${GREEN}✓ 构建验证通过${NC}"
    exit 0
fi
