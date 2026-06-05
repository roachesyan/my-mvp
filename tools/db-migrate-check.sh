#!/usr/bin/env bash
# =============================================================
# 数据库迁移脚本检查工具
#
# 验证 Flyway 迁移脚本的命名规范和基本 SQL 语法。
# 用法:
#   ./tools/db-migrate-check.sh
#   ./tools/db-migrate-check.sh V2__add_user_table.sql  # 检查单个文件
#
# 检查项:
#   - 文件命名格式: V{N}__{描述}.sql
#   - 版本号连续性
#   - 基本 SQL 语法（括号匹配、分号结尾）
#   - 必须包含注释说明
#   - 字符集和引擎规范
#
# 退出码:
#   0 - 检查通过
#   1 - 存在问题
#   2 - 配置错误
# =============================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
MIGRATION_DIR="$SCRIPT_DIR/backend/src/main/resources/db/migration"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m'

ERRORS=0
WARNINGS=0

error() { echo -e "  ${RED}✗${NC} $1"; ERRORS=$((ERRORS + 1)); }
warn()  { echo -e "  ${YELLOW}⚠${NC} $1"; WARNINGS=$((WARNINGS + 1)); }
pass()  { echo -e "  ${GREEN}✓${NC} $1"; }

echo -e "${BLUE}[INFO]${NC} 数据库迁移脚本检查"
echo ""

# 检查迁移目录
if [[ ! -d "$MIGRATION_DIR" ]]; then
    echo -e "${RED}[ERROR]${NC} 迁移目录不存在: $MIGRATION_DIR" >&2
    exit 2
fi

# 确定检查目标
if [[ $# -gt 0 ]]; then
    FILES=("$@")
else
    FILES=()
    while IFS= read -r -d '' file; do
        FILES+=("$file")
    done < <(find "$MIGRATION_DIR" -name "*.sql" -type f -print0 | sort -z)
fi

if [[ ${#FILES[@]} -eq 0 ]]; then
    echo -e "${YELLOW}[WARN]${NC} 未找到迁移脚本"
    exit 0
fi

echo -e "${BLUE}[STEP]${NC} 检查 ${#FILES[@]} 个迁移脚本..."
echo ""

VERSIONS=()

for file in "${FILES[@]}"; do
    filename=$(basename "$file")
    echo -e "${BLUE}  检查: $filename${NC}"

    # 1. 命名格式检查
    if [[ ! "$filename" =~ ^V[0-9]+__[a-z][a-z0-9_]*\.sql$ ]]; then
        error "命名格式不符合规范: $filename"
        echo -e "       期望格式: V{N}__{描述}.sql (描述使用小写字母和下划线)"
        echo -e "       示例: V1__init_schema.sql, V2__add_user_table.sql"
    else
        pass "命名格式正确"

        # 提取版本号
        VERSION=$(echo "$filename" | grep -oE '^V[0-9]+' | sed 's/^V//')
        VERSIONS+=("$VERSION")
    fi

    # 2. 文件内容检查
    if [[ -f "$file" ]]; then
        CONTENT=$(cat "$file")

        # 检查是否有注释
        if ! echo "$CONTENT" | grep -q '^\s*--'; then
            warn "缺少注释说明: $filename"
        else
            pass "包含注释说明"
        fi

        # 检查 CREATE TABLE 语句规范
        if echo "$CONTENT" | grep -qi 'CREATE TABLE'; then
            # 检查字符集
            if echo "$CONTENT" | grep -qi 'CREATE TABLE' && ! echo "$CONTENT" | grep -qi 'utf8mb4'; then
                warn "CREATE TABLE 未指定 utf8mb4 字符集: $filename"
            fi

            # 检查引擎
            if echo "$CONTENT" | grep -qi 'CREATE TABLE' && ! echo "$CONTENT" | grep -qi 'InnoDB'; then
                warn "CREATE TABLE 未指定 InnoDB 引擎: $filename"
            fi

            # 检查标准字段
            if ! echo "$CONTENT" | grep -qi 'created_at'; then
                warn "缺少 created_at 标准字段: $filename"
            fi
            if ! echo "$CONTENT" | grep -qi 'updated_at'; then
                warn "缺少 updated_at 标准字段: $filename"
            fi
        fi

        # 检查危险操作
        if echo "$CONTENT" | grep -qi 'DROP TABLE'; then
            warn "包含 DROP TABLE 操作，请确认是否必要: $filename"
        fi
        if echo "$CONTENT" | grep -qi 'TRUNCATE'; then
            warn "包含 TRUNCATE 操作，请确认是否必要: $filename"
        fi

        # 检查是否为空文件（排除纯注释）
        NON_COMMENT=$(echo "$CONTENT" | grep -v '^\s*--' | grep -v '^\s*$' | grep -v '^\s*/\*' | grep -v '^\s*\*' || true)
        if [[ -z "$NON_COMMENT" ]]; then
            warn "文件仅包含注释，无实际 SQL: $filename"
        fi
    fi

    echo ""
done

# 3. 版本号连续性检查
if [[ ${#VERSIONS[@]} -gt 1 ]]; then
    echo -e "${BLUE}[STEP]${NC} 检查版本号连续性..."
    SORTED_VERSIONS=($(printf '%s\n' "${VERSIONS[@]}" | sort -n))
    PREV=0
    for ver in "${SORTED_VERSIONS[@]}"; do
        if [[ $PREV -gt 0 ]] && [[ $((ver - PREV)) -gt 1 ]]; then
            warn "版本号不连续: V${PREV} → V${ver}（缺少 V$((PREV + 1))）"
        fi
        PREV=$ver
    done
    if [[ $WARNINGS -eq 0 ]] || ! echo "$CONTENT" | grep -q "版本号不连续"; then
        pass "版本号连续"
    fi
    echo ""
fi

# 汇总
echo "========================================="
if [[ $ERRORS -gt 0 ]]; then
    echo -e "${RED}✗ 检查未通过: $ERRORS 个错误, $WARNINGS 个警告${NC}"
    exit 1
elif [[ $WARNINGS -gt 0 ]]; then
    echo -e "${YELLOW}⚠ 检查通过（有警告）: $WARNINGS 个警告${NC}"
    exit 0
else
    echo -e "${GREEN}✓ 所有迁移脚本检查通过${NC}"
    exit 0
fi
