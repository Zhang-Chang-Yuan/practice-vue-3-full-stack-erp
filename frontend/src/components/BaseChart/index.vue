<template>
  <div class="base-chart" :style="{ height: height + 'px' }">
    <div ref="chartRef" class="chart-canvas"></div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  option: { type: Object, default: () => ({}) },
  height: { type: Number, default: 300 },
  loading: { type: Boolean, default: false }
})

const chartRef = ref(null)
let chart = null
let resizeObserver = null

function resizeChart() {
  if (chart) chart.resize()
}

function applyLoading() {
  if (!chart) return
  if (props.loading) {
    chart.showLoading('default', {
      text: '加载中...',
      color: '#409eff',
      textColor: '#909399',
      maskColor: 'rgba(255, 255, 255, 0.6)'
    })
  } else {
    chart.hideLoading()
  }
}

onMounted(() => {
  // onMounted 时容器一定已挂载，避免 "Initialize failed: invalid dom"
  if (!chartRef.value) return
  chart = echarts.init(chartRef.value)
  chart.setOption(props.option || {}, true)
  applyLoading()

  // 容器尺寸变化（窗口缩放、侧边栏折叠）都触发重绘；
  // 同时监听 window.resize 作为不支持 ResizeObserver 时的兜底
  if (typeof ResizeObserver !== 'undefined') {
    resizeObserver = new ResizeObserver(() => resizeChart())
    resizeObserver.observe(chartRef.value)
  }
  window.addEventListener('resize', resizeChart)
})

// 深度监听 option：父组件数据到位后 computed 会生成新 option，图表随之更新；
// notMerge=true 避免上一次的 series / 坐标轴残留
watch(
  () => props.option,
  (option) => {
    if (!chart) return
    chart.setOption(option || {}, true)
  },
  { deep: true }
)

watch(() => props.loading, applyLoading)

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeChart)
  if (resizeObserver) {
    resizeObserver.disconnect()
    resizeObserver = null
  }
  // 一定要 dispose，否则切页面次数多了内存里会堆一堆实例
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
.base-chart {
  width: 100%;
}

.chart-canvas {
  width: 100%;
  height: 100%;
}
</style>
