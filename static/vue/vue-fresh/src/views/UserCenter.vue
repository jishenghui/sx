<template>
  <div class="user-center-container">
    <h1 class="page-title">用户中心</h1>
    
    <div class="user-center-content">
      <!-- 侧边栏导航 -->
      <div class="sidebar">
        <div class="user-profile">
          <div class="avatar">
            <img src="@/assets/avatar.jpg" alt="用户头像" />
          </div>
          <h3 class="username">{{ userInfo.username }}</h3>
          <p class="user-role">{{ userInfo.role === 'admin' ? '管理员' : '普通用户' }}</p>
        </div>
        
        <nav class="nav-menu">
          <ul>
            <li :class="{ active: activeTab === 'profile' }">
              <button @click="switchTab('profile')">个人信息</button>
            </li>
            <li :class="{ active: activeTab === 'account' }">
              <button @click="switchTab('account')">账户管理</button>
            </li>
            <li :class="{ active: activeTab === 'orders' }">
              <button @click="switchTab('orders')">订单管理</button>
            </li>
            <li v-if="userInfo.role === 'admin'">
              <button @click="goToAdminPanel">管理员面板</button>
            </li>
          </ul>
        </nav>
      </div>
      
      <!-- 主内容区域 -->
      <div class="main-content">
        <!-- 个人信息 -->
        <div v-if="activeTab === 'profile'" class="tab-content">
          <h2>个人信息</h2>
          <div class="profile-form">
            <div class="form-group">
              <label>用户名：</label>
              <input type="text" v-model="userInfo.username" disabled />
            </div>
          </div>
        </div>
        
        <!-- 账户管理 -->
        <div v-if="activeTab === 'account'" class="tab-content">
          <h2>账户管理</h2>
          <div class="account-form">
            <div class="form-group">
              <label>当前密码：</label>
              <input type="password" v-model="passwordForm.currentPassword" />
            </div>
            <div class="form-group">
              <label>新密码：</label>
              <input type="password" v-model="passwordForm.newPassword" />
            </div>
            <div class="form-group">
              <label>确认新密码：</label>
              <input type="password" v-model="passwordForm.confirmPassword" />
            </div>
            <button @click="changePassword" class="btn-save">修改密码</button>
          </div>
        </div>
        
        <!-- 订单管理 -->
        <div v-if="activeTab === 'orders'" class="tab-content">
          <h2>我的订单</h2>
          <div class="orders-list">
            <div class="order-item" v-for="order in orders" :key="order.orderId">
              <div class="order-header">
                <span class="order-number">订单号：{{ order.orderId }}</span>
                <!-- 移除了状态显示，因为后端数据没有提供 -->
              </div>
              <div class="order-details">
                <div class="order-products">
                  <div class="product" v-for="item in order.orderItemVoList" :key="item.productId">
                    <img :src="getImagePath(item.imageUrl)" :alt="item.productName" />
                    <div class="product-info">
                      <h4>{{ item.productName }}</h4>
                      <p>¥{{ item.price }} × {{ item.quantity }}</p>
                    </div>
                  </div>
                </div>
                <div class="order-summary">
                  <p>总金额：<span class="amount">¥{{ order.totalAmount }}</span></p>
                  <button @click="viewOrder(order.orderId)" class="btn-view-order">查看详情</button>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 管理员面板 -->
        <div v-if="activeTab === 'admin' && userInfo.role === 'admin'" class="tab-content">
          <h2>管理员面板</h2>
          <div class="admin-panel">
            <div class="admin-stats">
              <div class="stat-card">
                <h3>用户总数</h3>
                <p class="stat-number">{{ adminStats.users }}</p>
              </div>
              <div class="stat-card">
                <h3>商品总数</h3>
                <p class="stat-number">{{ adminStats.products }}</p>
              </div>
              <div class="stat-card">
                <h3>订单总数</h3>
                <p class="stat-number">{{ adminStats.orders }}</p>
              </div>
            </div>
            
            <div class="admin-actions">
              <h3>管理操作</h3>
              <div class="action-buttons">
                <button @click="manageUsers" class="btn-admin">用户管理</button>
                <button @click="manageProducts" class="btn-admin">商品管理</button>
                <button @click="manageOrders" class="btn-admin">订单管理</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import httpRequest from '@/utils/request'
import { userApi, orderApi } from '@/api'
import { ElMessage } from 'element-plus'

export default {
  name: 'UserCenter',
  data() {
    return {
      activeTab: 'profile',
      userInfo: {
        user_id: 1,
        username: 'zhangsan',
        name: '张三',
        phone: '13800138000',
        email: 'zhangsan@example.com',
        address: '北京市朝阳区某某街道某某小区1号楼101室',
        role: 'user' // user 或 admin
      },
      passwordForm: {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      orders: [],
      adminStats: {
        users: 128,
        products: 45,
        orders: 205
      }
    }
  },
  methods: {
     getImagePath(imageUrl) {
       // 如果没有图片路径，返回默认图片
       if (!imageUrl) {
         return '@/assets/default-product.jpg';
       }
       
       // 根据不同的前缀情况处理图片路径
       if (imageUrl.startsWith('/api/static/images/')) {
         // 已经是完整的路径，直接使用
         return imageUrl;
       } else if (imageUrl.startsWith('/static/images/')) {
         // 需要添加/api前缀
         return `/api${imageUrl}`;
       } else if (imageUrl.startsWith('static/images/')) {
         // 缺少开头的斜杠，需要添加/api/
         return `/api/${imageUrl}`;
       } else if (imageUrl.startsWith('images/')) {
         // 缺少/static/前缀，需要添加/api/static/
         return `/api/static/${imageUrl}`;
       } else if (imageUrl.startsWith('/images/')) {
         // 需要添加/api/static前缀，注意substring(7)是为了去掉"/images/"前缀
         return `/api/static/images${imageUrl.substring(7)}`;
       } else if (imageUrl.startsWith('/')) {
         // 其他以/开头的路径，在前面加上/api/static/images
         return `/api/static/images${imageUrl}`;
       } else {
         // 默认情况，在前面加上/api/static/images/
         return `/api/static/images/${imageUrl}`;
       }
     },
      switchTab(tab) {
        this.activeTab = tab
    },
    async saveProfile() {
      try {
        // 保存用户信息逻辑
        const response = await userApi.updateUserInfo(this.userInfo)
        if (response.success) {
          ElMessage.success('用户信息保存成功')
          // 更新全局用户信息
          httpRequest.setUserInfo(this.userInfo, true)
        } else {
          ElMessage.error(response.message || '保存失败')
        }
      } catch (error) {
        console.error('保存用户信息失败:', error)
        ElMessage.error('保存用户信息过程中发生错误')
      }
    },
    async changePassword() {
      // 修改密码逻辑
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        ElMessage.warning('新密码与确认密码不一致')
        return
      }
      
      try {
        const response = await userApi.changePassword(
          this.passwordForm.currentPassword,
          this.passwordForm.newPassword
        )
        
        if (response.success) {
          ElMessage.success('密码修改成功')
          // 清空表单
          this.passwordForm = {
            currentPassword: '',
            newPassword: '',
            confirmPassword: ''
          }
        } else {
          ElMessage.error(response.message || '密码修改失败')
        }
      } catch (error) {
        console.error('修改密码失败:', error)
        ElMessage.error('修改密码过程中发生错误')
      }
    },
    viewOrder(orderId) {
      // 查看订单详情
      console.log('查看订单:', orderId)
      ElMessage.info(`查看订单 ${orderId} 详情`)
    },
    manageUsers() {
      // 用户管理
      console.log('用户管理')
      ElMessage.info('用户管理功能待实现')
    },
    manageProducts() {
      // 商品管理
      console.log('商品管理')
      ElMessage.info('商品管理功能待实现')
    },
    manageOrders() {
      // 订单管理
      console.log('订单管理')
      ElMessage.info('订单管理功能待实现')
    },
    goToAdminPanel() {
      // 导航到独立的管理员界面
      this.$router.push('/admin')
    }
  },
  async mounted() {
    // 检查用户是否已登录，优先使用备用检查方法
    const userInfo = httpRequest.getCurrentUser()
    const isLoggedIn = (userInfo && userInfo.username) || httpRequest.isLoggedIn()
    if (!isLoggedIn) {
      // 如果未登录，重定向到登录页面
      this.$router.push('/login')
      return
    }
    
    // 获取当前用户信息
    const currentUser = httpRequest.getCurrentUser()
    if (currentUser) {
      this.userInfo = { ...this.userInfo, ...currentUser }
    }
    
    // 获取用户订单信息
    try {
      const response = await orderApi.getUserOrders()
      // 根据后端返回的数据结构调整处理逻辑
      if (response.code === 200) {
        this.orders = response.data
      }
    } catch (error) {
      console.error('获取订单信息失败:', error)
    }
  }
}
</script>

<style scoped>
.user-center-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  text-align: center;
  margin-bottom: 30px;
  font-size: 28px;
  color: #333;
}

.user-center-content {
  display: flex;
  gap: 30px;
}

.sidebar {
  width: 250px;
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
}

.user-profile {
  padding: 30px 20px;
  text-align: center;
  background-color: #f9f9f9;
  border-bottom: 1px solid #eee;
}

.avatar {
  width: 80px;
  height: 80px;
  margin: 0 auto 15px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid #42b983;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.username {
  margin: 0 0 5px;
  font-size: 20px;
  color: #333;
}

.user-role {
  margin: 0;
  color: #42b983;
  font-weight: bold;
}

.nav-menu ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-menu li {
  border-bottom: 1px solid #eee;
}

.nav-menu li:last-child {
  border-bottom: none;
}

.nav-menu button {
  width: 100%;
  padding: 15px 20px;
  text-align: left;
  background: none;
  border: none;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.nav-menu button:hover {
  background-color: #f5f5f5;
}

.nav-menu li.active button {
  background-color: #42b983;
  color: white;
}

.main-content {
  flex: 1;
}

.tab-content {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 30px;
}

.tab-content h2 {
  margin-top: 0;
  margin-bottom: 25px;
  font-size: 24px;
  color: #333;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: bold;
  font-size: 16px;
}

.form-group input, .form-group textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
  box-sizing: border-box;
}

.form-group textarea {
  min-height: 100px;
  resize: vertical;
}

.btn-save {
  padding: 12px 30px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.btn-save:hover {
  background-color: #359c6d;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-item {
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background-color: #f9f9f9;
  border-bottom: 1px solid #eee;
}

.order-number {
  font-weight: bold;
}

.order-status {
  padding: 5px 10px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: bold;
}

.order-status.待支付 {
  background-color: #f56c6c;
  color: white;
}

.order-status.已支付 {
  background-color: #409eff;
  color: white;
}

.order-status.已发货 {
  background-color: #42b983;
  color: white;
}

.order-status.已完成 {
  background-color: #909399;
  color: white;
}

.order-details {
  padding: 20px;
}

.order-products {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  margin-bottom: 20px;
}

.product {
  display: flex;
  align-items: center;
  width: 200px;
  padding: 10px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.product img {
  width: 50px;
  height: 50px;
  margin-right: 10px;
  object-fit: cover;
  border-radius: 4px;
}

.product-info h4 {
  margin: 0 0 5px;
  font-size: 14px;
}

.product-info p {
  margin: 0;
  font-size: 14px;
  color: #f56c6c;
}

.order-summary {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.amount {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.btn-view-order {
  padding: 8px 16px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.btn-view-order:hover {
  background-color: #337ecc;
}

.admin-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  flex: 1;
  text-align: center;
  padding: 20px;
  border: 1px solid #eee;
  border-radius: 8px;
}

.stat-card h3 {
  margin: 0 0 15px;
  font-size: 18px;
  color: #333;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #42b983;
}

.admin-actions h3 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 20px;
  color: #333;
}

.action-buttons {
  display: flex;
  gap: 15px;
}

.btn-admin {
  padding: 12px 24px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.btn-admin:hover {
  background-color: #337ecc;
}
</style>