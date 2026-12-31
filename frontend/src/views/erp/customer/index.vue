<template>
  <div class="page-container">
    <div class="page-card">
      <h3 class="page-title">客户管理</h3>
      <p class="page-desc">
        对应题目：V02（表格列）、V06（查询条件）、V07（表单校验）、V09（提交）、V12（API 封装）、V19（防抖）、V23（权限按钮）
      </p>

      <!-- ================= 查询区 ================= -->
      <el-form :inline="true" :model="query" class="toolbar" @submit.prevent>
        <el-form-item label="客户">
          <el-input
            v-model="query.name"
            placeholder="编码 / 名称"
            clearable
            style="width: 200px"
            @input="handleKeywordInput"
            @clear="handleQuery"
          />
        </el-form-item>

        <el-form-item label="行业">
          <el-select v-model="query.industry" placeholder="全部" clearable style="width: 150px" @change="handleQuery">
            <el-option v-for="i in INDUSTRIES" :key="i" :label="i" :value="i" />
          </el-select>
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px" @change="handleQuery">
            <el-option v-for="d in dict.options.value" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>

        <div class="spacer" />

        <!-- v-hasPermi：按钮权限指令（见 V23） -->
        <el-button v-hasPermi="['erp:customer:add']" type="primary" icon="Plus" @click="openDialog()">
          新增客户
        </el-button>
      </el-form>

      <!-- ================= 列表 ================= -->
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="code" label="客户编码" width="110" />
        <el-table-column prop="name" label="客户名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="industry" label="行业" width="120" />
        <el-table-column prop="contact" label="联系人" width="100" />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="salesman" label="业务员" width="100" />
        <el-table-column prop="creditLimit" label="信用额度(元)" width="150" align="right">
          <template #default="{ row }">{{ formatMoney(row.creditLimit) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="dict.typeOf(row.status)" size="small">{{ dict.labelOf(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <Pagination
        v-model:page="query.pageNum"
        v-model:limit="query.pageSize"
        :total="total"
        @pagination="getList"
      />
    </div>

    <!-- ================= 新增 / 编辑弹窗 ================= -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑客户' : '新增客户'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="客户编码" prop="code">
          <el-input v-model="form.code" placeholder="例如 C1013" />
        </el-form-item>
        <el-form-item label="客户名称" prop="name">
          <el-input v-model="form.name" placeholder="公司全称" />
        </el-form-item>
        <el-form-item label="行业" prop="industry">
          <el-select v-model="form.industry" placeholder="请选择" style="width: 100%">
            <el-option v-for="i in INDUSTRIES" :key="i" :label="i" :value="i" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系人" prop="contact">
          <el-input v-model="form.contact" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="11 位手机号" />
        </el-form-item>
        <el-form-item label="信用额度" prop="creditLimit">
          <el-input-number v-model="form.creditLimit" :min="0" :step="10000" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="业务员" prop="salesman">
          <el-input v-model="form.salesman" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">合作中</el-radio>
            <el-radio :label="0">已停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import { listCustomer, addCustomer, updateCustomer, delCustomer } from '@/api/customer'
import { useDict } from '@/composables/useDict'
import { useDebounce } from '@/composables/useDebounce'

defineOptions({ name: 'Customer' })

const INDUSTRIES = ['汽车零部件', '电子制造', '家电装配', '机械装备', '新能源']
const dict = useDict('customerStatus')

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  industry: undefined,
  status: undefined
})

// ============ 列表加载 ============
async function getList() {
  loading.value = true
  try {
    const res = await listCustomer(query)
    list.value = res.rows || []
    total.value = res.total || 0
  } catch (e) {
    ElMessage.error('客户列表加载失败')
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNum = 1
  getList()
}

// 重置：清空查询条件并重新请求，不能只清 UI（否则表格还挂着旧结果）
function handleReset() {
  query.name = ''
  query.industry = undefined
  query.status = undefined
  query.pageNum = 1
  getList()
}

// 关键词输入防抖：连续输入只在停手 300ms 后请求一次
const debouncedSearch = useDebounce(() => handleQuery(), 300)

function handleKeywordInput() {
  debouncedSearch()
}

// ============ 弹窗 ============
const dialogVisible = ref(false)
const formRef = ref(null)
const defaultForm = () => ({
  id: undefined,
  code: '',
  name: '',
  industry: '',
  contact: '',
  phone: '',
  creditLimit: 500000,
  salesman: '',
  status: 1
})
const form = reactive(defaultForm())
// 记录打开弹窗时的原始手机号：历史数据存在旧格式号码，编辑时未改动则放行校验
const originalPhone = ref('')

const rules = {
  code: [{ required: true, message: '客户编码不能为空', trigger: 'blur' }],
  name: [{ required: true, message: '客户名称不能为空', trigger: 'blur' }],
  industry: [{ required: true, message: '请选择行业', trigger: 'change' }],
  phone: [
    { required: true, message: '联系电话不能为空', trigger: 'blur' },
    {
      // 新增客户或改动了手机号：必须符合 11 位手机号格式；编辑历史客户且未改动旧号码时放行
      validator: (rule, value, callback) => {
        if (!value) return callback()
        if (form.id && value === originalPhone.value) return callback()
        if (/^1[3-9]\d{9}$/.test(value)) return callback()
        callback(new Error('手机号格式不正确'))
      },
      trigger: 'blur'
    }
  ],
  creditLimit: [{ required: true, type: 'number', min: 1, message: '请输入大于 0 的信用额度', trigger: ['blur', 'change'] }],
  salesman: [{ required: true, message: '业务员不能为空', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function openDialog(row) {
  Object.assign(form, defaultForm(), row || {})
  originalPhone.value = row?.phone || ''
  dialogVisible.value = true
}

async function submitForm() {
  if (submitting.value) return
  submitting.value = true
  try {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return

    const res = form.id ? await updateCustomer(form) : await addCustomer(form)
    if (res.code !== 200) {
      ElMessage.error(res.msg || '保存失败')
      return
    }
    ElMessage.success(form.id ? '修改成功' : '新增成功')
    dialogVisible.value = false
    getList()
  } catch (e) {
    ElMessage.error(e?.response?.data?.msg || e?.message || '保存失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除客户「${row.name}」吗？`, '提示', { type: 'warning' })
    await delCustomer(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') {
      ElMessage.error(e?.response?.data?.msg || e?.message || '删除失败')
    }
  }
}

function formatMoney(v) {
  return Number(v || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

onMounted(getList)
</script>
