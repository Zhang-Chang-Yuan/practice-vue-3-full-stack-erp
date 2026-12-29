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

        <!-- TODO V06-1：行业下拉（el-select 里用 v-for 渲染 INDUSTRIES 选项，加 clearable） -->
        <el-form-item label="行业">
          <el-select v-model="query.industry" placeholder="全部" clearable style="width: 150px" @change="handleQuery">
            <!-- 你的 el-option 写在这里 -->
          </el-select>
        </el-form-item>

        <!-- TODO V06-2：状态下拉（数据来自 useDict('customerStatus').options） -->
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px" @change="handleQuery">
            <!-- 你的 el-option 写在这里 -->
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <!-- TODO V06-3：重置按钮 → resetQuery()（要真的把条件清空再查一次） -->
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>

        <div class="spacer" />

        <!-- v-hasPermi：按钮权限指令（见 V23），未实现前按钮一直显示 -->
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

        <!--
          TODO V02-1：信用额度列（prop=creditLimit）
            要求：右对齐 + 千分位 + 两位小数（3,500,000.00），表头写「信用额度(元)」
            提示：用 el-table-column 的 #default="{ row }" 插槽
          TODO V02-2：状态列
            要求：用 dict.typeOf(row.status) 给 el-tag 上色，内容用 dict.labelOf(row.status)
                  （字典函数本身也是 TODO V17，所以先做 V17 这里才有颜色）
          TODO V02-3：操作列（宽 140，fixed="right"）
            要求：编辑按钮 → openDialog(row)；删除按钮 → handleDelete(row)
                  删除前用 ElMessageBox.confirm 二次确认
        -->
      </el-table>

      <!-- 分页：分页组件本身是 TODO V08 -->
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

// TODO V06-3
function handleReset() {
  // 提示：把 name / industry / status 清空（undefined），pageNum 归 1，然后 getList()
  ElMessage.info('TODO V06：重置还没实现')
}

/**
 * TODO V19：给输入框套一层防抖
 *   1) const debouncedSearch = useDebounce(() => handleQuery(), 300)
 *   2) 这里改成调 debouncedSearch()
 *   验收：连续快速输入 5 个字符，Network 里只出现 1 次 customer/list 请求
 */
function handleKeywordInput() {
  handleQuery()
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

const rules = {
  code: [{ required: true, message: '客户编码不能为空', trigger: 'blur' }],
  name: [{ required: true, message: '客户名称不能为空', trigger: 'blur' }],
  /**
   * TODO V07：补齐校验规则
   *   industry  ：必选
   *   phone     ：必填 + 手机号格式 /^1[3-9]\d{9}$/（自定义 message「手机号格式不正确」）
   *   creditLimit：必填 + 数字 + 大于 0（用 type: 'number'）
   *   salesman  ：必填
   *   status    ：必填
   * 验收：清空行业直接点确定 → 表单项下方出现红字提示，弹窗不关闭
   */
}

function openDialog(row) {
  Object.assign(form, defaultForm(), row || {})
  dialogVisible.value = true
}

/**
 * TODO V09：提交
 *   1) await formRef.value.validate()，校验不过直接 return
 *   2) 有 form.id → updateCustomer，否则 addCustomer（两个接口在 TODO V12 里补）
 *   3) 成功：ElMessage.success、关闭弹窗、getList() 刷新
 *   4) 失败：把后端 msg 用 ElMessage.error 显示（编码重复就是走这里）
 *   5) submitting 在 finally 里复位
 */
async function submitForm() {
  ElMessage.warning('TODO V09：提交逻辑还没写；另外 TODO V12 的 add/update 接口也还没实现')
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除客户「${row.name}」吗？`, '提示', { type: 'warning' })
    await delCustomer(row.id)
    ElMessage.success('删除成功')
    getList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败（V12 未实现时会走到这里）')
  }
}

onMounted(getList)
</script>
