<template>
  <div v-if="total > 0" class="pagination-wrapper">
    <!--
      分页组件：只有一个页面（total <= limit）时也保留分页条，
      这样「每页条数」选择器始终可切换，不需要先翻页才能改每页条数。
      数据为空（total = 0）时不显示，避免空列表下面挂一条无意义的分页。
    -->
    <el-pagination
      :current-page="page"
      :page-size="limit"
      :page-sizes="pageSizes"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      background
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup>
const props = defineProps({
  total: { type: Number, default: 0 },
  page: { type: Number, default: 1 },
  limit: { type: Number, default: 10 },
  pageSizes: { type: Array, default: () => [10, 20, 50] }
})

const emit = defineEmits(['update:page', 'update:limit', 'pagination'])

// 顺序很重要：先 emit update:page / update:limit 同步父组件的 v-model，
// 再 emit pagination 触发查询。否则父组件 getList() 读到的还是旧的页码 / 每页条数。
function handleSizeChange(size) {
  if (size === props.limit) return
  emit('update:limit', size)
  // 切换每页条数后回到第 1 页，避免停留在超出新总页数的页码上
  emit('update:page', 1)
  emit('pagination')
}

function handleCurrentChange(current) {
  if (current === props.page) return
  emit('update:page', current)
  emit('pagination')
}
</script>

<style scoped>
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 12px 0 0;
}
</style>
