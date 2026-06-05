#!/usr/bin/env bash
# =============================================================
# API 类型生成工具
#
# 从后端 OpenAPI/Swagger 文档自动生成前端 TypeScript 类型定义。
# 用法:
#   ./tools/gen-api-types.sh                           # 从运行中的后端获取
#   ./tools/gen-api-types.sh docs/api/openapi.json     # 从本地文件生成
#
# 前置条件:
#   - 后端服务运行中（或提供本地 OpenAPI JSON 文件）
#   - Node.js 已安装
#
# 输出:
#   frontend/src/types/api.generated.ts
#
# 退出码:
#   0 - 生成成功
#   1 - 生成失败
#   2 - 配置错误
# =============================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
FRONTEND_DIR="$SCRIPT_DIR/frontend"
TYPES_DIR="$FRONTEND_DIR/src/types"
OUTPUT_FILE="$TYPES_DIR/api.generated.ts"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# API 文档来源
API_SOURCE="${1:-}"
API_DOC_URL="${API_DOC_URL:-http://localhost:8080/v3/api-docs}"

echo -e "${BLUE}[INFO]${NC} API TypeScript 类型生成工具"
echo ""

# 步骤 1: 获取 OpenAPI 文档
SPEC_FILE=""

if [[ -n "$API_SOURCE" ]] && [[ -f "$API_SOURCE" ]]; then
    # 使用本地文件
    SPEC_FILE="$API_SOURCE"
    echo -e "${GREEN}  使用本地文件: $SPEC_FILE${NC}"
else
    # 从运行中的后端获取
    echo -e "${BLUE}[STEP]${NC} 从后端获取 OpenAPI 文档..."

    if ! curl -s --max-time 3 "$API_DOC_URL" > /dev/null 2>&1; then
        echo -e "${RED}[ERROR]${NC} 无法连接后端服务: $API_DOC_URL" >&2
        echo ""
        echo "  请确保:"
        echo "    1. 后端服务正在运行"
        echo "    2. Springdoc OpenAPI 已配置"
        echo "    3. 或提供本地 OpenAPI JSON 文件作为参数"
        echo ""
        echo "  用法: ./tools/gen-api-types.sh [openapi.json]"
        exit 2
    fi

    SPEC_FILE="/tmp/openapi-spec-$$.json"
    curl -s "$API_DOC_URL" -o "$SPEC_FILE"
    echo -e "${GREEN}  已获取 OpenAPI 文档${NC}"
fi

# 验证 JSON 格式
if ! python3 -c "import json; json.load(open('$SPEC_FILE'))" 2>/dev/null; then
    echo -e "${RED}[ERROR]${NC} OpenAPI 文档不是有效的 JSON" >&2
    exit 1
fi

# 步骤 2: 生成 TypeScript 类型
echo -e "${BLUE}[STEP]${NC} 生成 TypeScript 类型定义..."

mkdir -p "$TYPES_DIR"

# 使用 Python 从 OpenAPI schema 生成 TypeScript 接口
python3 << 'PYTHON_SCRIPT' - "$SPEC_FILE" "$OUTPUT_FILE"
import json
import sys
from datetime import datetime

spec_file = sys.argv[1]
output_file = sys.argv[2]

with open(spec_file) as f:
    spec = json.load(f)

lines = []
lines.append("// =============================================================")
lines.append(f"// 自动生成的 API 类型定义")
lines.append(f"// 生成时间: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
lines.append(f"// 来源: OpenAPI {spec.get('openapi', '3.0')}")
lines.append(f"// 注意: 此文件由 tools/gen-api-types.sh 自动生成，请勿手动修改")
lines.append("// =============================================================")
lines.append("")
lines.append("/* eslint-disable */")
lines.append("")

def openapi_type_to_ts(schema, indent=0):
    """将 OpenAPI schema 转换为 TypeScript 类型"""
    if not schema:
        return "unknown"

    if "$ref" in schema:
        ref_name = schema["$ref"].split("/")[-1]
        return ref_name

    schema_type = schema.get("type", "object")

    if schema_type == "string":
        if schema.get("format") == "date-time":
            return "string"  # ISO date string
        if schema.get("enum"):
            return " | ".join(f'"{v}"' for v in schema["enum"])
        return "string"
    elif schema_type == "integer" or schema_type == "number":
        return "number"
    elif schema_type == "boolean":
        return "boolean"
    elif schema_type == "array":
        items_type = openapi_type_to_ts(schema.get("items", {}))
        return f"{items_type}[]"
    elif schema_type == "object":
        props = schema.get("properties", {})
        if not props:
            return "Record<string, unknown>"
        # 内联对象
        return "object"
    else:
        return "unknown"

# 生成 schemas
schemas = spec.get("components", {}).get("schemas", {})

if schemas:
    lines.append("// ======================== 数据模型 ========================")
    lines.append("")

    for name, schema in schemas.items():
        description = schema.get("description", "")
        if description:
            lines.append(f"/** {description} */")

        schema_type = schema.get("type", "object")

        if schema_type == "object" or "properties" in schema:
            required = set(schema.get("required", []))
            lines.append(f"export interface {name} {{")

            for prop_name, prop_schema in schema.get("properties", {}).items():
                prop_desc = prop_schema.get("description", "")
                optional = "?" if prop_name not in required else ""
                ts_type = openapi_type_to_ts(prop_schema)

                if prop_desc:
                    lines.append(f"  /** {prop_desc} */")
                lines.append(f"  {prop_name}{optional}: {ts_type};")

            lines.append("}")
            lines.append("")

        elif schema.get("enum"):
            values = schema["enum"]
            lines.append(f"export type {name} = {' | '.join(repr(v) for v in values)};")
            lines.append("")

# 生成 API 路径类型
paths = spec.get("paths", {})
if paths:
    lines.append("// ======================== API 路径 ========================")
    lines.append("")
    lines.append("export const API_PATHS = {")

    for path, methods in paths.items():
        for method, operation in methods.items():
            if method in ("get", "post", "put", "delete", "patch"):
                operation_id = operation.get("operationId", "")
                summary = operation.get("summary", "")
                if operation_id:
                    comment = f"  /** {method.upper()} {path}"
                    if summary:
                        comment += f" - {summary}"
                    comment += " */"
                    lines.append(comment)
                    lines.append(f"  {operation_id}: '{path}',")

    lines.append("} as const;")
    lines.append("")

# 写入文件
with open(output_file, "w") as f:
    f.write("\n".join(lines) + "\n")

type_count = len(schemas)
path_count = sum(len(m) for m in paths.values())
print(f"生成完成: {type_count} 个类型, {path_count} 个 API 路径")
PYTHON_SCRIPT

if [[ $? -eq 0 ]]; then
    echo -e "${GREEN}  ✓ 类型定义已生成: $OUTPUT_FILE${NC}"

    # 格式化生成的文件
    if [[ -d "$FRONTEND_DIR/node_modules" ]]; then
        cd "$FRONTEND_DIR"
        npx prettier --write "$OUTPUT_FILE" 2>/dev/null || true
        cd "$SCRIPT_DIR"
    fi
else
    echo -e "${RED}[ERROR]${NC} 类型生成失败" >&2
    exit 1
fi

# 清理临时文件
if [[ "$SPEC_FILE" == /tmp/openapi-spec-* ]]; then
    rm -f "$SPEC_FILE"
fi

echo ""
echo -e "${GREEN}✓ API 类型生成完成${NC}"
echo -e "  输出: frontend/src/types/api.generated.ts"
echo -e "  提示: 在代码中使用 import type { ... } from '@/types/api.generated'"
