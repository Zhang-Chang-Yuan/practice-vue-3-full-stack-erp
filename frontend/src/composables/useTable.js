import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

/**
 * 列表页通用逻辑（若依里的 useTable 思路）
 *
 * TODO V16：实现 4 件事
 *   V16-1 getList()：loading=true → await api(query) → 写入 list/total → finally loading=false
 *          - 失败时 ElMessage.error 并把 list 置空
 *   V16-2 handleQuery()：pageNum 回到 1 再 getList()
 *   V16-3 resetQuery()：把 query 里除 pageNum/pageSize 之外的字段恢复成默认值，再 handleQuery()
 *   V16-4 handleSizeChange(size) / handleCurrentChange(page)：改分页参数后重新 getList()
 *  验收见 exercises/L4-composition-state.md 第 16 题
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
    // TODO V16-1
    ElMessage.warning('TODO V16：useTable.getList 未实现')
  }

  function handleQuery() {
    // TODO V16-2
  }

  function resetQuery() {
    // TODO V16-3
  }

  function handleSizeChange(size) {
    // TODO V16-4
  }

  function handleCurrentChange(page) {
    // TODO V16-4
  }

  return { loading, list, total, query, getList, handleQuery, resetQuery, handleSizeChange, handleCurrentChange }
}
