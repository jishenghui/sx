<template>
  <div class="login-container">
    <div class="login-box">
      <h2>用户登录</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username">用户名:</label>
          <input 
            type="text" 
            id="username" 
            v-model="loginForm.username" 
            required 
            placeholder="请输入用户名"
          />
        </div>
        <div class="form-group">
          <label for="password">密码:</label>
          <input 
            type="password" 
            id="password" 
            v-model="loginForm.password" 
            required 
            placeholder="请输入密码"
          />
        </div>
        <div class="form-group checkbox-group">
          <input 
            type="checkbox" 
            id="remember" 
            v-model="loginForm.remember"
          />
          <label for="remember">记住我</label>
        </div>
        <div class="form-group">
          <label>用户类型:</label>
          <div class="radio-group">
            <label class="radio-label">
              <input 
                type="radio" 
                value="user" 
                v-model="loginForm.role" 
                name="role"
              />
              普通用户
            </label>
            <label class="radio-label">
              <input 
                type="radio" 
                value="admin" 
                v-model="loginForm.role" 
                name="role"
              />
              管理员
            </label>
          </div>
        </div>
        <button type="submit" class="login-button" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
      <div class="login-footer">
        <router-link to="/register">还没有账号？立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { userApi } from '@/api'
import { ElMessage } from 'element-plus'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: '',
        role: 'user', // 默认为普通用户
        remember: false
      },
      loading: false
    }
  },
  methods: {
    async handleLogin() {
      if (!this.loginForm.username || !this.loginForm.password) {
        ElMessage.error('请输入用户名和密码')
        return
      }

      try {
        const res = await userApi.login(this.loginForm.username, this.loginForm.password, this.loginForm.role)
        if (res.success) {
          ElMessage.success('登录成功')
          // 根据用户角色决定跳转页面
          if (res.data && res.data.role === 'admin') {
            // 管理员跳转到管理员界面
            this.$router.push('/admin')
          } else {
            // 普通用户跳转到首页
            this.$router.push('/')
          }
          // 使用nextTick确保路由跳转完成后再刷新页面
          // this.$nextTick(() => {
          //   window.location.reload()
          // })
        } else {
          ElMessage.error(res.message || '登录失败')
        }
      } catch (error) {
        console.error('登录失败:', error)
        ElMessage.error('登录失败: ' + error.message)
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 140px);
  background-color: #f5f5f5;
  padding: 20px;
}

.login-box {
  background: white;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.login-box h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  color: #555;
  font-weight: 500;
}

.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
  box-sizing: border-box;
}

.form-group input:focus {
  border-color: #42b983;
  outline: none;
}

.checkbox-group {
  display: flex;
  align-items: center;
}

.checkbox-group input {
  width: auto;
  margin-right: 8px;
}

.radio-group {
  display: flex;
  gap: 20px;
}

.radio-label {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-weight: normal !important;
  margin-bottom: 0 !important;
}

.radio-label input[type="radio"] {
  width: auto;
  margin-right: 6px;
}

.login-button {
  width: 100%;
  padding: 12px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.login-button:hover:not(:disabled) {
  background-color: #359c6d;
}

.login-button:disabled {
  background-color: #a0a0a0;
  cursor: not-allowed;
}

.login-footer {
  text-align: center;
  margin-top: 20px;
}

.login-footer a {
  color: #42b983;
  text-decoration: none;
}

.login-footer a:hover {
  text-decoration: underline;
}
</style>