import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

/**
 * 列表页通用逻辑（若依里的 useTable 思路）
 *
 * 集中管理列表页的 loading / list / total / query，以及查询、重置、分页动作。
 * 后端分页接口约定返回 { rows, total }（响应拦截器已把 response.data 拆出来）。
 *
 * @param {Function} api 列表接口，签名 (query) => Promise<{ rows, total }>
 * @param {Object}   defaultQuery 查询条件默认值
 */
export function useTable(api, defaultQuery = {}) {
  const loading = ref(false)
  const list = ref([])
  const total = ref(0)
  const query = reactive({ pageNum: 1, pageSize: 10, ...defaultQuery })

  async function getList() {
    loading.value = true
    try {
      const res = await api(query)
      list.value = Array.isArray(res?.rows) ? res.rows : []
      total.value = Number(res?.total ?? 0) || 0
    } catch (error) {
      // 失败时清空列表并提示，保证表格空但不白屏
      list.value = []
      total.value = 0
      ElMessage.error(error?.response?.data?.msg || '列表数据加载失败，请稍后重试')
    } finally {
      loading.value = false
    }
  }

  function handleQuery() {
    query.pageNum = 1
    return getList()
  }

  function resetQuery() {
    // 保留用户当前选择的 pageSize，其余非分页字段恢复默认值；
    // defaultQuery 里没有的字段置为 undefined，避免残留上一次的查询条件。
    const currentPageSize = query.pageSize
    for (const key of Object.keys(query)) {
      if (key === 'pageNum' || key === 'pageSize') continue
      query[key] = Object.prototype.hasOwnProperty.call(defaultQuery, key)
        ? defaultQuery[key]
        : undefined
    }
    for (const key of Object.keys(defaultQuery)) {
      if (key === 'pageNum' || key === 'pageSize') continue
      if (!(key in query)) query[key] = defaultQuery[key]
    }
    query.pageNum = 1
    query.pageSize = currentPageSize
    return handleQuery()
  }

  function handleSizeChange(size) {
    query.pageSize = size
    query.pageNum = 1
    return getList()
  }

  function handleCurrentChange(page) {
    query.pageNum = page
    return getList()
  }

  return { loading, list, total, query, getList, handleQuery, resetQuery, handleSizeChange, handleCurrentChange }
}
