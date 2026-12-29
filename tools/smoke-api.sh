#!/usr/bin/env bash
# 后端接口冒烟：逐个请求并打印 HTTP 状态 + 关键计数
# 用法：bash tools/smoke-api.sh [http://127.0.0.1:8080]
set -u
BASE="${1:-http://127.0.0.1:8080}"

check() {
  local path="$1" label="$2"
  local body code
  body=$(curl -s -m 10 -w '\n%{http_code}' "$BASE$path" 2>/dev/null)
  code=$(printf '%s' "$body" | tail -n1)
  body=$(printf '%s' "$body" | sed '$d')
  printf "%-38s %-6s %s\n" "$path" "$code" "$(printf '%s' "$body" | head -c 150)"
}

echo "目标：$BASE"
echo
check "/api/customer/list?pageNum=1&pageSize=2"   "客户"
check "/api/material/list"                        "物料"
check "/api/salesOrder/list?pageNum=1&pageSize=2" "订单"
check "/api/salesOrder/1"                         "订单详情"
check "/api/workOrder/list?pageNum=1&pageSize=2"  "工单"
check "/api/arInvoice/list?pageNum=1&pageSize=2&overdueOnly=true" "逾期发票"
check "/api/bi/kpi"                               "KPI"
check "/api/bi/salesTrend?months=6"               "趋势"
check "/api/bi/topCustomers?limit=5"              "TOP客户"
check "/api/bi/categoryShare"                     "分类占比"
check "/api/bi/workOrderStatus"                   "工单状态"
check "/api/bi/aging"                             "账龄"
echo
echo "登录接口（POST）："
curl -s -m 10 -X POST "$BASE/api/login" -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' | head -c 300
echo
