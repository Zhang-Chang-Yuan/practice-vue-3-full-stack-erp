#!/usr/bin/env bash
# 扫描前端源码里的 TODO Vxx 标记，输出 24 题的完成进度
# 用法：bash tools/check-todos.sh            # 全量
#       bash tools/check-todos.sh V01 V16    # 只看指定题号
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$ROOT/frontend/src"

if [ ! -d "$SRC" ]; then
  echo "找不到源码目录：$SRC"
  exit 1
fi

list=()
if [ $# -gt 0 ]; then
  list=("$@")
else
  for i in $(seq 1 24); do list+=("$(printf 'V%02d' "$i")"); done
fi

done_cnt=0
total_cnt=0
printf "%-6s %-10s %s\n" "题目" "状态" "位置"
printf "%-6s %-10s %s\n" "----" "------" "----"
for v in "${list[@]}"; do
  total_cnt=$((total_cnt+1))
  hits=$(grep -rn "TODO ${v}\b" "$SRC" 2>/dev/null || true)
  n=$(printf '%s' "$hits" | grep -c . || true)
  if [ "$n" -eq 0 ]; then
    printf "%-6s %-10s %s\n" "$v" "✅ 完成" ""
    done_cnt=$((done_cnt+1))
  else
    printf "%-6s %-10s %s\n" "$v" "⬜ 待做($n)" ""
    printf '%s\n' "$hits" | sed "s|$ROOT/||" | sed 's/^/        /'
  fi
done

echo
echo "进度：$done_cnt / $total_cnt 题完成"
if [ "$done_cnt" -eq "$total_cnt" ]; then
  echo "全部 TODO 已清空 —— 记得再跑一遍 npm run build，确认没有语法错误。"
fi
