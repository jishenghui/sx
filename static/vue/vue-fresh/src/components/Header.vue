<template>
  <header class="header">
    <div class="container">
      <div class="header-content">
        <!-- Logo -->
        <div class="logo">
          <router-link to="/">
            <img src="@/assets/logo.png" alt="生鲜商城" class="logo-img" />
            <span class="logo-text">生鲜商城</span>
          </router-link>
        </div>
        
        <!-- 导航菜单 -->
        <nav class="nav-menu">
          <router-link to="/" class="nav-item" exact-active-class="active">首页</router-link>
          <router-link to="/products" class="nav-item" active-class="active">生鲜列表</router-link>
        </nav>
        
        <!-- 顶部功能按钮 -->
        <div class="header-actions">
          <!-- 搜索框 -->
          <div class="search-box">
            <input 
              type="text" 
              placeholder="搜索生鲜..." 
              class="search-input"
              v-model="searchKeyword"
              @keyup.enter="handleSearch"
            />
            <button @click="handleSearch" class="search-button">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16">
                <path d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001c.03.04.062.078.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1.007 1.007 0 0 0-.115-.1zM12 6.5a5.5 5.5 0 1 1-11 0 5.5 5.5 0 0 1 11 0z"/>
              </svg>
            </button>
          </div>
          
          <!-- 购物车 -->
          <router-link to="/cart" class="action-button cart-button">
            <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="currentColor" viewBox="0 0 16 16">
              <path d="M0 1.5A.5.5 0 0 1 .5 1H2a.5.5 0 0 1 .485.379L2.89 3H14.5a.5.5 0 0 1 .491.592l-1.5 8A.5.5 0 0 1 13 12H4a.5.5 0 0 1-.491-.408L2.01 3.607 1.61 2H.5a.5.5 0 0 1-.5-.5zM3.102 4l1.313 7h8.17l1.313-7H3.102zM5 12a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm7 0a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm-7 1a1 1 0 1 1 0 2 1 1 0 0 1 0-2zm7 1a1 1 0 1 1 0 2 1 1 0 0 1 0-2z"/>
            </svg>
          </router-link>
          
          <!-- 用户信息 -->
          <div class="user-info" v-if="isLoggedIn">
            <span class="welcome-text">欢迎，{{ username }}！</span>
            <router-link to="/user" class="action-button user-button">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="currentColor" viewBox="0 0 16 16">
                <path d="M11 6a3 3 0 1 1-6 0 3 3 0 0 1 6 0z"/>
                <path fill-rule="evenodd" d="M0 8a8 8 0 1 1 16 0A8 8 0 0 1 0 8zm8-7a7 7 0 0 0-5.468 11.37C3.242 11.226 4.805 10 8 10s4.757 1.225 5.468 2.37A7 7 0 0 0 8 1z"/>
              </svg>
            </router-link>
            <button @click="logout" class="logout-button">退出</button>
          </div>
          
          <!-- 登录/注册 -->
          <div class="auth-buttons" v-else>
            <router-link to="/login" class="action-button login-button">登录</router-link>
            <router-link to="/register" class="action-button register-button">注册</router-link>
          </div>
        </div>
      </div>
    </div>
  </header>
</template>

<script>
import httpRequest from '@/utils/request'
import { cartApi } from '@/api'
import { ElMessage } from 'element-plus'

export default {
  name: 'Header',
  data() {
    return {
      searchKeyword: '',
      isLoggedIn: false,
      username: '',
      cartCount: 0 // 购物车商品数量
    }
  },
  methods: {
    handleSearch() {
      if (this.searchKeyword.trim()) {
        this.$router.push({
          path: '/products',
          query: { keyword: this.searchKeyword }
        })
        this.searchKeyword = ''
      }
    },
    async logout() {
      try {
        // 调用登出接口
        await httpRequest.logout()
        // 更新登录状态
        this.isLoggedIn = false
        this.username = ''
        // 重新加载页面以确保状态同步
        window.location.reload()
      } catch (error) {
        console.error('登出失败:', error)
      }
    },
    // 添加检查登录状态的方法
    checkLoginStatus() {
      console.log('检查登录状态...')
      // 优先使用备用检查方法获取用户信息
      const userInfo = httpRequest.getCurrentUser()
      console.log('备用用户信息检查:', userInfo)
      if (userInfo && userInfo.username) {
        this.isLoggedIn = true
        this.username = userInfo.username
        console.log('登录状态:', this.isLoggedIn)
        console.log('用户名:', this.username)
        // 获取购物车数量
        // this.fetchCartCount()
      } else {
        this.isLoggedIn = httpRequest.isLoggedIn()
        console.log('登录状态:', this.isLoggedIn)
        if (this.isLoggedIn) {
          const currentUser = httpRequest.getCurrentUser()
          console.log('用户信息:', currentUser)
          this.username = currentUser && currentUser.username ? currentUser.username : ''
          console.log('用户名:', this.username)
          // 获取购物车数量
          // this.fetchCartCount()
        } else {
          this.username = ''
        }
      }
    }
    // 获取购物车数量
    // async fetchCartCount() {
    //   try {
    //     const response = await cartApi.getCart()
    //     if (response.code === 200) {
    //       // 计算购物车商品总数量
    //       this.cartCount = response.data.reduce((total, item) => total + item.quantity, 0)
    //     } else {
    //       ElMessage.error(response.msg || '获取购物车失败')
    //       // 注意：这里不应该在获取购物车失败时跳转到登录页
    //       // 因为用户可能只是未添加商品到购物车，而不是未登录
    //       // 如果需要检查登录状态，应该通过其他方式
    //     }
    //   } catch (error) {
    //     console.error('获取购物车失败:', error)
    //     // 不应该在获取购物车失败时跳转到登录页
    //     // 这可能会导致已登录用户被错误地重定向到登录页
    //   }
    // }
  },
  mounted() {
    // 从全局请求类获取登录状态
    this.checkLoginStatus()
    
    // 监听登录状态变化
    this.handleStorageChange = (e) => {
      if (e.key === 'userInfo' || e.key === 'token') {
        this.checkLoginStatus()
      }
    }
    window.addEventListener('storage', this.handleStorageChange)
  },
  // 在组件销毁前移除事件监听器
  beforeUnmount() {
    window.removeEventListener('storage', this.handleStorageChange)
  }
}
</script>

<style scoped>
.header {
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
}

.logo a {
  display: flex;
  align-items: center;
  text-decoration: none;
}

.logo-img {
  height: 40px;
  margin-right: 10px;
}

.logo-text {
  font-size: 24px;
  font-weight: bold;
  color: #42b983;
}

.nav-menu {
  display: flex;
  gap: 30px;
}

.nav-item {
  text-decoration: none;
  font-size: 18px;
  color: #333;
  padding: 8px 0;
  position: relative;
  transition: color 0.3s;
}

.nav-item:hover,
.nav-item.active {
  color: #42b983;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
  background-color: #42b983;
  border-radius: 3px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.search-box {
  display: flex;
  align-items: center;
  border: 1px solid #ddd;
  border-radius: 20px;
  overflow: hidden;
}

.search-input {
  padding: 8px 15px;
  border: none;
  outline: none;
  width: 200px;
  font-size: 14px;
}

.search-button {
  padding: 8px 15px;
  background-color: #42b983;
  border: none;
  cursor: pointer;
  transition: background-color 0.3s;
}

.search-button:hover {
  background-color: #359c6d;
}

.search-button svg {
  fill: white;
}

.action-button {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  text-decoration: none;
  color: #333;
  transition: color 0.3s;
}

.action-button:hover {
  color: #42b983;
}

.cart-button {
  position: relative;
}

.cart-count {
  position: absolute;
  top: -8px;
  right: -8px;
  background-color: #f56c6c;
  color: white;
  font-size: 12px;
  font-weight: bold;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.welcome-text {
  font-size: 16px;
  color: #333;
}

.logout-button {
  padding: 6px 12px;
  background-color: #f56c6c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.logout-button:hover {
  background-color: #e45c5c;
}

.auth-buttons {
  display: flex;
  gap: 10px;
}

.login-button, .register-button {
  padding: 8px 16px;
  border-radius: 4px;
  text-decoration: none;
  font-size: 16px;
  transition: background-color 0.3s;
}

.login-button {
  background-color: #409eff;
  color: white;
}

.login-button:hover {
  background-color: #337ecc;
}

.register-button {
  background-color: #42b983;
  color: white;
}

.register-button:hover {
  background-color: #359c6d;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-content {
    flex-wrap: wrap;
    height: auto;
    padding: 10px 0;
  }
  
  .nav-menu {
    order: 3;
    width: 100%;
    justify-content: center;
    gap: 15px;
    margin-top: 10px;
  }
  
  .search-input {
    width: 150px;
  }
  
  .user-info {
    gap: 10px;
  }
  
  .welcome-text {
    font-size: 14px;
  }
}
</style>