<template>
  <div class="stat-card">
    <div class="stat-head">
      <span class="stat-label">{{ label }}</span>
      <el-icon class="stat-icon"><component :is="icon" /></el-icon>
    </div>

    <div class="stat-body">
      <span class="stat-value">{{ displayValue }}</span>
      <span v-if="unit" class="stat-unit">{{ unit }}</span>
    </div>

    <!-- TODO V01-2：trend 不为 null 时显示趋势 -->
    <!-- 规则：trend > 0 → 绿色 ↑ + 百分比；trend < 0 → 红色 ↓ + 百分比；等于 0 → 灰色 — -->
    <!-- 用 v-if / v-else-if / v-else 三选一，别用 v-show 堆两个元素 -->
    <div v-if="trend === null" class="stat-trend stat-trend--empty">较上月 —</div>

    <div class="stat-extra">
      <slot />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: { type: String, required: true },
  value: { type: [Number, String], default: null },
  unit: { type: String, default: '' },
  precision: { type: Number, default: 0 },
  icon: { type: String, default: 'DataLine' },
  trend: { type: Number, default: null }
})

/**
 * 数字展示
 *
 * TODO V01-1：实现 displayValue
 *   1) value 为 null / undefined / '' → 返回 '--'
 *   2) 数字按 precision 四舍五入后「千分位」展示，例如 27747133.4 + precision 2 → 27,747,133.40
 *   3) 不要用 toFixed 直接拼，先 toFixed 再拆整数位加逗号（或者用 toLocaleString）
 *   4) 如果嫌麻烦，用 Intl.NumberFormat('zh-CN', { minimumFractionDigits: precision, maximumFractionDigits: precision })
 *   验收见 exercises/L1-basics.md 第 1 题
 */
const displayValue = computed(() => {
  return props.value === null || props.value === undefined ? '--' : props.value
})
</script>

<style scoped>
.stat-card {
  background: #fff;
  border-radius: 6px;
  padding: 16px 18px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #909399;
  font-size: 13px;
}

.stat-icon {
  color: #c0c4cc;
  font-size: 18px;
}

.stat-body {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  font-variant-numeric: tabular-nums;
}

.stat-unit {
  font-size: 13px;
  color: #909399;
}

.stat-trend {
  font-size: 12px;
}

.stat-trend--empty {
  color: #c0c4cc;
}

.stat-extra {
  font-size: 12px;
  color: #909399;
}
</style>
