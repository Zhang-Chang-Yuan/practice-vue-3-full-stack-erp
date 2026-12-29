<template>
  <div class="base-chart" :style="{ height: height + 'px' }">
    <!--
      TODO V20：把这里变成真正的 ECharts 容器
      步骤（建议按顺序做，做完一步页面就变一点）：
        1) <div ref="chartRef" class="chart-canvas"></div> 替换掉 el-empty
        2) import * as echarts from 'echarts'
        3) onMounted：echarts.init(chartRef.value) 初始化实例，然后 setOption(props.option)
        4) watch(() => props.option, (opt) => chart.setOption(opt, true), { deep: true })
        5) 监听 window resize（或 ResizeObserver）→ chart.resize()
        6) onBeforeUnmount：移除监听 + chart.dispose()
      验收：工作台两张图能出来；把浏览器窗口拖窄，图跟着变；切到别的页面再回来不报
      "Initialize failed: invalid dom"
    -->
    <el-empty description="TODO V20：图表组件待实现（components/BaseChart）" :image-size="60" />
  </div>
</template>

<script setup>
defineProps({
  option: { type: Object, default: () => ({}) },
  height: { type: Number, default: 300 },
  loading: { type: Boolean, default: false }
})
</script>

<style scoped>
.base-chart {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-canvas {
  width: 100%;
  height: 100%;
}
</style>
