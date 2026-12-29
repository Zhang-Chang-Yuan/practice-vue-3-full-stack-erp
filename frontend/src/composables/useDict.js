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
 * TODO V17：补两个映射函数
 *   labelOf(value)：拿到字典项的中文；找不到时返回 value 本身（保证不显示空白）
 *   typeOf(value)：拿到 el-tag 的 type；找不到返回 'info'
 * 现在 labelOf 直接返回原值、typeOf 总是 info，所以状态标签全是灰色的
 */
export function useDict(name) {
  const options = computed(() => DICTS[name] || [])

  function labelOf(value) {
    // TODO V17-1
    return value
  }

  function typeOf(value) {
    // TODO V17-2
    return 'info'
  }

  return { options, labelOf, typeOf }
}
