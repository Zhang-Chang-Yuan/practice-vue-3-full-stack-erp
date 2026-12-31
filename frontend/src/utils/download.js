/**
 * 前端导出 CSV（不经过后端，纯浏览器能力）
 *
 * 导出范围：表格当前页（rows 就是当前页的行），不额外请求接口
 * - 表头 = columns 的 label；数据行按 prop 取值，null/undefined 输出空串
 * - 值含英文逗号、双引号、换行时用双引号包裹，内部双引号写成 "" 转义
 * - 行分隔 \r\n，开头加 UTF-8 BOM（\ufeff），Excel 打开中文不乱码
 *
 * @param {Array}  rows    数据行（数组对象）
 * @param {Array}  columns 列定义：[{ label: '发票号', prop: 'invoiceNo' }, ...]
 * @param {String} filename 文件名（不带扩展名；已带 .csv 时不重复追加）
 */
export function exportCsv(rows, columns, filename = 'export') {
  const data = Array.isArray(rows) ? rows : []
  const cols = Array.isArray(columns) ? columns : []

  // 单元格转义：null/undefined → ''；含逗号/引号/换行 → 双引号包裹并把内部 " 写成 ""
  function escapeCell(value) {
    if (value === null || value === undefined) return ''
    const text = String(value)
    if (/[",\r\n]/.test(text)) {
      return '"' + text.replace(/"/g, '""') + '"'
    }
    return text
  }

  const header = cols.map((col) => escapeCell(col.label)).join(',')
  const body = data.map((row) => cols.map((col) => escapeCell(row?.[col.prop])).join(','))
  // 开头加 BOM，Excel 才能按 UTF-8 识别中文
  const content = '\ufeff' + [header, ...body].join('\r\n')

  const blob = new Blob([content], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  const baseName = String(filename || 'export')
  link.href = url
  link.download = baseName.toLowerCase().endsWith('.csv') ? baseName : `${baseName}.csv`
  link.style.display = 'none'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  // 必须在 click 之后再释放，否则部分浏览器下载失败
  URL.revokeObjectURL(url)
}
