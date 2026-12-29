<template>
  <div class="pagination-wrapper">
    <!--
      TODO V08：实现分页组件
      要求：
        1) 用 el-pagination，layout 用「total, sizes, prev, pager, next, jumper」
        2) props：total（总条数）、page（当前页）、limit（每页条数）、pageSizes
        3) 切页 / 改每页条数时：先 emit('update:page') / emit('update:limit')，再 emit('pagination')
           —— 这样父组件 v-model:page / v-model:limit 才能双向同步
        4) 只有一页（total <= limit）时可以选择隐藏，但要在 README 里说明你的取舍
      验收：客户列表点第二页，表格数据变了、URL 里的请求参数 pageNum=2
    -->
    <span class="pagination-placeholder">TODO V08：分页组件还没实现，当前只能看第一页</span>
  </div>
</template>

<script setup>
defineProps({
  total: { type: Number, default: 0 },
  page: { type: Number, default: 1 },
  limit: { type: Number, default: 10 },
  pageSizes: { type: Array, default: () => [10, 20, 50] }
})

const emit = defineEmits(['update:page', 'update:limit', 'pagination'])
</script>

<style scoped>
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 12px 0 0;
}

.pagination-placeholder {
  color: #c0c4cc;
  font-size: 12px;
}
</style>
