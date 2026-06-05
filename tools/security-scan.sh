#!/usr/bin/env bash
# =============================================================
# 依赖安全扫描工具
#
# 对前端和后端依赖进行漏洞扫描。
# 用法:
#   ./tools/security-scan.sh              # 扫描前后端
#   ./tools/security-scan.sh frontend     # 仅扫描前端
#   ./tools/security-scan.sh backend      # 仅扫描后端
#
# 退出码:
#   0 - 无高危漏洞
#   1 - 发现高危漏洞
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
HAS_CRITICAL=false

echo -e "${BLUE}[INFO]${NC} 依赖安全扫描 (目标: $TARGET)"
echo ""

# 前端安全扫描
scan_frontend() {
    echo -e "${BLUE}[STEP]${NC} 前端依赖安全扫描..."

    if [[ ! -f "$FRONTEND_DIR/package.json" ]]; then
        echo -e "${YELLOW}[WARN]${NC} 未找到 package.json，跳过前端扫描"
        return 0
    fi

    cd "$FRONTEND_DIR"

    # pnpm audit
    echo -e "${BLUE}  运行 pnpm audit...${NC}"
    AUDIT_OUTPUT=$(pnpm audit --json 2>/dev/null || true)

    if [[ -n "$AUDIT_OUTPUT" ]]; then
        # 解析 audit 结果
        CRITICAL=$(echo "$AUDIT_OUTPUT" | python3 -c "
import json, sys
try:
    data = json.load(sys.stdin)
    meta = data.get('metadata', {}).get('vulnerabilities', {})
    critical = meta.get('critical', 0)
    high = meta.get('high', 0)
    moderate = meta.get('moderate', 0)
    low = meta.get('low', 0)
    print(f'{critical},{high},{moderate},{low}')
except:
    print('0,0,0,0')
" 2>/dev/null || echo "0,0,0,0")

        IFS=',' read -r CRIT HIGH MOD LOW <<< "$CRITICAL"

        if [[ $CRIT -gt 0 ]] || [[ $HIGH -gt 0 ]]; then
            echo -e "${RED}  发现高危漏洞: critical=$CRIT, high=$HIGH, moderate=$MOD, low=$LOW${NC}"
            HAS_CRITICAL=true
        elif [[ $MOD -gt 0 ]] || [[ $LOW -gt 0 ]]; then
            echo -e "${YELLOW}  发现低风险漏洞: moderate=$MOD, low=$LOW${NC}"
        else
            echo -e "${GREEN}  ✓ 未发现已知漏洞${NC}"
        fi
    else
        # pnpm audit 无 JSON 输出时用普通模式
        if pnpm audit 2>&1 | grep -qi "no known vulnerabilities"; then
            echo -e "${GREEN}  ✓ 未发现已知漏洞${NC}"
        else
            pnpm audit 2>&1 | tail -5
        fi
    fi

    cd "$SCRIPT_DIR"
}

# 后端安全扫描
scan_backend() {
    echo -e "${BLUE}[STEP]${NC} 后端依赖安全扫描..."

    if [[ ! -f "$BACKEND_DIR/pom.xml" ]]; then
        echo -e "${YELLOW}[WARN]${NC} 未找到 pom.xml，跳过后端扫描"
        return 0
    fi

    cd "$BACKEND_DIR"

    # 检查是否有 OWASP dependency-check 插件
    if grep -q "dependency-check" pom.xml 2>/dev/null; then
        echo -e "${BLUE}  运行 OWASP Dependency Check...${NC}"
        if mvn org.owasp:dependency-check-maven:check -q 2>&1; then
            echo -e "${GREEN}  ✓ OWASP 检查通过${NC}"
        else
            echo -e "${RED}  OWASP 检查发现问题${NC}"
            HAS_CRITICAL=true
        fi
    else
        # 使用 mvn dependency:tree 检查已知问题依赖
        echo -e "${BLUE}  检查已知问题依赖...${NC}"

        DEP_TREE=$(mvn dependency:tree -q 2>/dev/null || true)

        # 检查已知有漏洞的常见库版本
        KNOWN_VULNERABLE=(
            "log4j-core:2\.[0-9]\."       # Log4Shell
            "commons-collections:3\.[0-2]" # 反序列化漏洞
            "fastjson:1\.[12]\."           # Fastjson 漏洞
            "spring-core:5\.[0-2]\."       # 旧版 Spring
        )

        FOUND_ISSUES=false
        for pattern in "${KNOWN_VULNERABLE[@]}"; do
            if echo "$DEP_TREE" | grep -qE "$pattern"; then
                echo -e "${RED}  发现可能有漏洞的依赖: $(echo "$DEP_TREE" | grep -E "$pattern" | head -1 | tr -s ' ')${NC}"
                FOUND_ISSUES=true
            fi
        done

        if [[ "$FOUND_ISSUES" == false ]]; then
            echo -e "${GREEN}  ✓ 未发现已知问题依赖${NC}"
        else
            HAS_CRITICAL=true
        fi

        echo -e "${YELLOW}  提示: 建议在 pom.xml 中添加 OWASP dependency-check-maven 插件进行完整扫描${NC}"
    fi

    cd "$SCRIPT_DIR"
}

# 执行扫描
case "$TARGET" in
    frontend|fe|front)
        scan_frontend
        ;;
    backend|be|back)
        scan_backend
        ;;
    all|both)
        scan_frontend
        echo ""
        scan_backend
        ;;
    *)
        echo -e "${RED}[ERROR]${NC} 未知目标: $TARGET" >&2
        echo "  可选: all, frontend, backend"
        exit 2
        ;;
esac

# 汇总
echo ""
echo "========================================="
if [[ "$HAS_CRITICAL" == true ]]; then
    echo -e "${RED}✗ 发现高危安全漏洞，请尽快修复${NC}"
    exit 1
else
    echo -e "${GREEN}✓ 安全扫描通过${NC}"
    exit 0
fi
