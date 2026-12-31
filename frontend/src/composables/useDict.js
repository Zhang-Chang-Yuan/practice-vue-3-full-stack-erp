import { computed } from 'vue'

/**
 * 业务字典（若依里的 useDict）
 * 每个字典项：{ value 后端值, label 展示文案, type el-tag 类型 }
 */
export const DICTS = {
  orderStatus: [
    { value: '待审核', label: '待审核', type: 'info' },
    { value: '已审核', label: '已审核', type: 'primary' },
    { value: '部分发货', label: '部分发货', type: 'warning' },
    { value: '已完成', label: '已完成', type: 'success' },
    { value: '已取消', label: '已取消', type: 'danger' }
  ],
  workOrderStatus: [
    { value: '待开工', label: '待开工', type: 'info' },
    { value: '生产中', label: '生产中', type: 'primary' },
    { value: '已完工', label: '已完工', type: 'success' },
    { value: '已关闭', label: '已关闭', type: 'danger' }
  ],
  invoiceStatus: [
    { value: '未收款', label: '未收款', type: 'danger' },
    { value: '部分收款', label: '部分收款', type: 'warning' },
    { value: '已收清', label: '已收清', type: 'success' }
  ],
  customerStatus: [
    { value: 1, label: '合作中', type: 'success' },
    { value: 0, label: '已停用', type: 'info' }
  ]
}

/**
 * 在 DICTS[name] 里按 value 查找字典项。
 * labelOf(value)：找不到时回退为 value 本身，保证不显示空白。
 * typeOf(value)：找不到时回退为 'info'（灰色 tag）。
 * 说明：这里用 === 严格比较，客户状态字典的 value 是后端返回的数字 1/0；
 * 如果后续后端改成返回字符串 "1"/"0"，需要改成宽松比较或统一转成字符串。
 */
export function useDict(name) {
  const options = computed(() => DICTS[name] || [])

  function findItem(value) {
    return (DICTS[name] || []).find((item) => item.value === value)
  }

  function labelOf(value) {
    const item = findItem(value)
    return item ? item.label : value
  }

  function typeOf(value) {
    const item = findItem(value)
    return item ? item.type : 'info'
  }

  return { options, labelOf, typeOf }
}
