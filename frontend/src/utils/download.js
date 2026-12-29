import { ElMessage } from 'element-plus'

/**
 * 前端导出 CSV（不经过后端，纯浏览器能力）
 *
 * @param {Array}  rows    数据行（数组对象）
 * @param {Array}  columns 列定义：[{ label: '发票号', prop: 'invoiceNo' }, ...]
 * @param {String} filename 文件名（不带扩展名）
 *
 * TODO V22：实现导出逻辑
 *   1) 表头行：columns.map(c => c.label).join(',')
 *   2) 数据行：columns.map(c => 取值(c.prop))，值要处理：
 *        - null / undefined → 空串
 *        - 含英文逗号、双引号、换行 → 用双引号包裹，内部双引号写成两个（"" 转义）
 *   3) 行与行之间用 \r\n 连接
 *   4) 前面加 UTF-8 BOM（'\ufeff'），否则 Excel 打开中文会乱码
 *   5) new Blob([content], { type: 'text/csv;charset=utf-8' })
 *      → URL.createObjectURL → 造一个 a[download] 点一下 → revokeObjectURL
 *   验收见 exercises/L5-advanced.md 第 22 题
 */
export function exportCsv(rows, columns, filename = 'export') {
  ElMessage.warning('TODO V22：导出还没实现，先在 utils/download.js 里补上 exportCsv')
  console.warn('TODO V22 rows=', rows?.length, 'columns=', columns?.length, filename)
}
