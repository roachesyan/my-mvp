#!/usr/bin/env bash
# =============================================================
# Docker 服务健康检查工具
#
# 检查 docker compose 管理的服务健康状态。
# 用法:
#   ./tools/docker-health.sh            # 检查所有服务
#   ./tools/docker-health.sh mysql      # 检查指定服务
#   ./tools/docker-health.sh --wait     # 等待所有服务就绪
#
# 退出码:
#   0 - 所有服务健康
#   1 - 存在不健康的服务
#   2 - Docker 未安装或未运行
# =============================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")/.." && pwd)"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 参数解析
WAIT_MODE=false
SERVICE_NAME=""
WAIT_TIMEOUT="${WAIT_TIMEOUT:-60}"  # 默认等待 60 秒

for arg in "$@"; do
    case "$arg" in
        --wait|-w)
            WAIT_MODE=true
            ;;
        --timeout=*)
            WAIT_TIMEOUT="${arg#*=}"
            ;;
        *)
            SERVICE_NAME="$arg"
            ;;
    esac
done

echo -e "${BLUE}[INFO]${NC} Docker 服务健康检查"
echo ""

# 检查 Docker 是否可用
if ! command -v docker &>/dev/null; then
    echo -e "${RED}[ERROR]${NC} Docker 未安装" >&2
    exit 2
fi

if ! docker info &>/dev/null; then
    echo -e "${RED}[ERROR]${NC} Docker 未运行" >&2
    exit 2
fi

# 检查 docker-compose.yml 是否存在
if [[ ! -f "$SCRIPT_DIR/docker-compose.yml" ]]; then
    echo -e "${RED}[ERROR]${NC} 未找到 docker-compose.yml" >&2
    exit 2
fi

cd "$SCRIPT_DIR"

# 获取服务状态
check_services() {
    local target="${1:-}"
    local all_healthy=true

    if [[ -n "$target" ]]; then
        SERVICES="$target"
    else
        SERVICES=$(docker compose ps --services 2>/dev/null || true)
    fi

    if [[ -z "$SERVICES" ]]; then
        echo -e "${YELLOW}[WARN]${NC} 没有运行中的服务"
        return 1
    fi

    echo -e "${BLUE}[STEP]${NC} 服务状态:"
    echo ""

    while IFS= read -r service; do
        [[ -z "$service" ]] && continue

        # 获取容器状态
        STATUS=$(docker compose ps "$service" --format "{{.Status}}" 2>/dev/null || echo "not found")
        HEALTH=$(docker compose ps "$service" --format "{{.Health}}" 2>/dev/null || echo "")

        if echo "$STATUS" | grep -qi "up"; then
            if [[ -n "$HEALTH" ]] && echo "$HEALTH" | grep -qi "healthy"; then
                echo -e "  ${GREEN}●${NC} $service: ${GREEN}healthy${NC} ($STATUS)"
            elif [[ -n "$HEALTH" ]] && echo "$HEALTH" | grep -qi "unhealthy"; then
                echo -e "  ${RED}●${NC} $service: ${RED}unhealthy${NC} ($STATUS)"
                all_healthy=false
            else
                echo -e "  ${GREEN}●${NC} $service: ${GREEN}running${NC} ($STATUS)"
            fi
        elif echo "$STATUS" | grep -qi "exit"; then
            echo -e "  ${RED}●${NC} $service: ${RED}exited${NC} ($STATUS)"
            all_healthy=false
        else
            echo -e "  ${YELLOW}●${NC} $service: ${YELLOW}$STATUS${NC}"
            all_healthy=false
        fi
    done <<< "$SERVICES"

    if [[ "$all_healthy" == true ]]; then
        return 0
    else
        return 1
    fi
}

# 等待模式
if [[ "$WAIT_MODE" == true ]]; then
    echo -e "${BLUE}[STEP]${NC} 等待服务就绪 (超时: ${WAIT_TIMEOUT}s)..."
    echo ""

    ELAPSED=0
    INTERVAL=3

    while [[ $ELAPSED -lt $WAIT_TIMEOUT ]]; do
        if check_services "$SERVICE_NAME" 2>/dev/null; then
            echo ""
            echo -e "${GREEN}✓ 所有服务已就绪 (耗时: ${ELAPSED}s)${NC}"
            exit 0
        fi

        sleep $INTERVAL
        ELAPSED=$((ELAPSED + INTERVAL))
        echo -e "  ${YELLOW}等待中... (${ELAPSED}s/${WAIT_TIMEOUT}s)${NC}"
    done

    echo ""
    echo -e "${RED}✗ 等待超时 (${WAIT_TIMEOUT}s)${NC}" >&2
    echo ""
    check_services "$SERVICE_NAME"
    exit 1
fi

# 普通检查模式
if check_services "$SERVICE_NAME"; then
    echo ""
    echo -e "${GREEN}✓ 所有服务健康${NC}"

    # 额外信息：端口映射
    echo ""
    echo -e "${BLUE}[INFO]${NC} 端口映射:"
    docker compose ps --format "table {{.Service}}\t{{.Ports}}" 2>/dev/null | tail -n +2 | sed 's/^/  /'

    exit 0
else
    echo ""
    echo -e "${RED}✗ 存在不健康的服务${NC}" >&2
    echo ""
    echo "  建议:"
    echo "    docker compose logs <service>    # 查看日志"
    echo "    docker compose restart <service> # 重启服务"
    echo "    docker compose up -d             # 启动所有服务"
    exit 1
fi
