<template>
  <div class="order-success-container">
    <div class="success-content">
      <div class="success-icon">
        <svg xmlns="http://www.w3.org/2000/svg" width="80" height="80" fill="currentColor" viewBox="0 0 16 16">
          <path d="M8 15A7 7 0 1 1 8 1a7 7 0 0 1 0 14zm0 1A8 8 0 1 0 8 0a8 8 0 0 0 0 16z"/>
          <path d="M10.97 4.97a.235.235 0 0 0-.02.022L7.477 9.417 5.384 7.323a.75.75 0 0 0-1.06 1.06L6.97 11.03a.75.75 0 0 0 1.079-.02l3.992-4.99a.75.75 0 0 0-1.071-1.05z"/>
        </svg>
      </div>
      
      <h1 class="success-title">订单提交成功！</h1>
      
      <p class="success-message">
        感谢您的购买，订单已成功提交。我们将会尽快为您处理。
      </p>
      
      <div class="order-info">
        <p><strong>订单号：</strong>{{ orderNumber }}</p>
        <p><strong>应付金额：</strong><span class="amount">¥{{ orderAmount.toFixed(2) }}</span></p>
      </div>
      
      <div class="action-buttons">
        <router-link to="/" class="btn-home">返回首页</router-link>
        <router-link to="/orders" class="btn-orders">查看订单</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { orderApi } from '@/api'

export default {
  name: 'OrderSuccess',
  data() {
    return {
      orderNumber: '202304150001',
      orderAmount: 48.50
    }
  },
  async mounted() {
    // 从路由参数中获取订单信息
    if (this.$route.query.orderId) {
      this.orderNumber = this.$route.query.orderId
    }
    if (this.$route.query.amount) {
      this.orderAmount = parseFloat(this.$route.query.amount)
    }
    
    // 调用支付成功API
    if (this.$route.query.orderId) {
      try {
        const response = await orderApi.paySuccess(this.$route.query.orderId)
        if (response.code === 200) {
          console.log('支付成功:', response)
        } else {
          console.error('支付失败:', response.msg)
        }
      } catch (error) {
        console.error('支付失败:', error)
      }
    }
  }
}
</script>

<style scoped>
.order-success-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 70vh;
  padding: 20px;
}

.success-content {
  text-align: center;
  max-width: 500px;
  padding: 40px;
  border: 1px solid #eee;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.success-icon {
  color: #42b983;
  margin-bottom: 20px;
}

.success-title {
  font-size: 28px;
  color: #333;
  margin-bottom: 15px;
}

.success-message {
  font-size: 18px;
  color: #666;
  margin-bottom: 30px;
  line-height: 1.6;
}

.order-info {
  background-color: #f9f9f9;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 30px;
  text-align: left;
}

.order-info p {
  margin: 10px 0;
  font-size: 16px;
}

.amount {
  color: #f56c6c;
  font-weight: bold;
  font-size: 18px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.btn-home, .btn-orders {
  padding: 12px 24px;
  text-decoration: none;
  border-radius: 4px;
  font-size: 16px;
  transition: background-color 0.3s;
}

.btn-home {
  background-color: #42b983;
  color: white;
}

.btn-home:hover {
  background-color: #359c6d;
}

.btn-orders {
  background-color: #409eff;
  color: white;
}

.btn-orders:hover {
  background-color: #337ecc;
}
</style>