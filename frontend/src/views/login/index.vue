<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-head">
        <div class="login-logo">E</div>
        <div>
          <h2>ERP 练习台</h2>
          <p>Vue 3 + Element Plus + Spring Boot（若依分层风格）</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="handleLogin">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="admin" prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="admin123" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
      </el-form>

      <div class="login-tip">
        演示账号：admin / admin123（练习环境不做真实鉴权，登录守卫见 TODO V13）
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: 'admin', password: 'admin123' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await userStore.login(form)
    // 注意：登录态落盘逻辑在 store 的 TODO V18-1 里，没做之前刷新页面会丢
    ElMessage.success('登录成功：' + (res?.data?.nickname || form.username))
    router.push('/dashboard')
  } catch (e) {
    ElMessage.error('登录失败：' + (e?.response?.data?.msg || e.message))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2d3d 0%, #2d4a6b 100%);
}

.login-card {
  width: 380px;
  background: #fff;
  border-radius: 8px;
  padding: 28px 28px 22px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.25);
}

.login-head {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 18px;
}

.login-logo {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: #409eff;
  color: #fff;
  font-weight: 700;
  font-size: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-head h2 {
  margin: 0;
  font-size: 18px;
}

.login-head p {
  margin: 2px 0 0;
  font-size: 12px;
  color: #909399;
}

.login-btn {
  width: 100%;
  margin-top: 4px;
}

.login-tip {
  margin-top: 14px;
  font-size: 12px;
  line-height: 18px;
  color: #909399;
}
</style>
