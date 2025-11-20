<template>
  <div class="checkout-container">
    <h1 class="page-title">确认订单</h1>
    
    <div class="checkout-content">
      <!-- 用户信息 -->
      <div class="user-info-section">
        <h2>收货信息</h2>
        <div class="user-info">
          <p><strong>收货人：</strong>{{ userInfo.name }}</p>
          <p><strong>联系电话：</strong>{{ userInfo.phone }}</p>
          <p><strong>收货地址：</strong>{{ userInfo.address }}</p>
        </div>
        <button @click="editUserInfo" class="btn-edit">编辑</button>
      </div>
      
      <!-- 订单商品 -->
      <div class="order-items-section" v-if="orderData && orderData.orderItemVoList">
        <h2>商品信息</h2>
        <div class="order-items">
          <div class="order-item" v-for="item in orderData.orderItemVoList" :key="item.productId">
            <div class="item-image">
              <img :src="item.imageUrl || '@/assets/default-product.jpg'" :alt="item.productName" />
            </div>
            <div class="item-details">
              <h3>{{ item.productName }}</h3>
              <p class="item-price">¥{{ item.price }} × {{ item.quantity }}</p>
            </div>
            <div class="item-total">
              ¥{{ (item.price * item.quantity).toFixed(2) }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 订单汇总 -->
      <div class="order-summary-section">
        <h2>订单汇总</h2>
        <div class="order-summary">
          <div class="summary-row">
            <span>商品总价：</span>
            <span>¥{{ orderTotal.toFixed(2) }}</span>
          </div>
          <div class="summary-row">
            <span>运费：</span>
            <span>¥0.00</span>
          </div>
          <div class="summary-row total">
            <span>应付总额：</span>
            <span class="total-price">¥{{ orderTotal.toFixed(2) }}</span>
          </div>
        </div>
      </div>
      
      <!-- 提交订单 -->
      <div class="submit-section">
        <button @click="submitOrder" class="btn-submit">提交订单</button>
      </div>
    </div>
  </div>
</template>

<script>
import { orderApi } from '@/api'

export default {
  name: 'Checkout',
  data() {
    return {
      orderData: null,
      userInfo: {
        name: '张三',
        phone: '13800138000',
        address: '北京市朝阳区某某街道某某小区1号楼101室'
      },
      orderId: null // 创建订单后返回的订单ID
    }
  },
  computed: {
    orderTotal() {
      if (this.orderData && this.orderData.orderItemVoList) {
        return this.orderData.orderItemVoList.reduce((total, item) => total + (item.price * item.quantity), 0)
      }
      return 0
    }
  },
  methods: {
    editUserInfo() {
      // 编辑用户信息逻辑
      console.log('编辑用户信息')
      alert('编辑用户信息功能待实现')
    },
    async submitOrder() {
      try {
        // 构造订单数据
        const products = this.orderData.orderItemVoList.map(item => ({
          productId: item.productId,
          num: item.quantity
        }))
        
        // 调用创建订单API
        const orderResponse = await orderApi.createOrder(products)
        
        if (orderResponse.code === 200) {
          console.log('订单创建成功:', orderResponse)
          // 保存订单ID
          this.orderId = orderResponse.data.orderId
          
          // 调用支付成功API
          const payResponse = await orderApi.paySuccess(this.orderId)
          console.log('支付成功:', payResponse)
          
          if (payResponse.code === 200) {
            // 跳转到订单成功页面，传递订单信息
            this.$router.push({
              path: '/order-success',
              query: {
                orderId: this.orderId,
                amount: this.orderTotal
              }
            })
          } else {
            alert('支付失败: ' + payResponse.msg)
          }
        } else {
          console.error('订单创建失败:', orderResponse.msg)
          alert('订单创建失败: ' + orderResponse.msg)
        }
      } catch (error) {
        console.error('订单处理失败:', error)
        alert('订单处理失败，请稍后重试')
      }
    }
  },
  mounted() {
    // 从路由参数中获取订单数据
    console.log('路由查询参数:', this.$route.query)
    if (this.$route.query.orderData) {
      try {
        console.log('接收到的orderData字符串:', this.$route.query.orderData)
        this.orderData = JSON.parse(this.$route.query.orderData)
        console.log('解析后的orderData:', this.orderData)
      } catch (error) {
        console.error('解析orderData失败:', error)
      }
    } else {
      // 如果没有传递订单数据，使用默认数据（用于测试）
      console.log('未接收到orderData，使用默认数据')
      this.orderData = {
        orderItemVoList: [
          {
            productId: 1,
            productName: '红富士苹果',
            price: 12.8,
            quantity: 2,
            imageUrl: '@/assets/apple.jpg'
          },
          {
            productId: 3,
            productName: '山东樱桃',
            price: 29.9,
            quantity: 1,
            imageUrl: '@/assets/cherry.jpg'
          }
        ]
      }
    }
    console.log('最终的orderData:', this.orderData)
  }
}
</script>

<style scoped>
.checkout-container {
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

.checkout-content {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.user-info-section, .order-items-section, .order-summary-section {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 20px;
}

.user-info-section h2, .order-items-section h2, .order-summary-section h2 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 20px;
  color: #333;
}

.user-info {
  margin-bottom: 20px;
}

.user-info p {
  margin: 10px 0;
  font-size: 16px;
}

.btn-edit {
  padding: 8px 16px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.btn-edit:hover {
  background-color: #337ecc;
}

.order-items {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.order-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.item-image {
  width: 60px;
  height: 60px;
  margin-right: 15px;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 4px;
}

.item-details {
  flex: 1;
}

.item-details h3 {
  margin: 0 0 10px;
  font-size: 16px;
}

.item-price {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.item-total {
  font-size: 16px;
  font-weight: bold;
  color: #f56c6c;
}

.order-summary .summary-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.order-summary .summary-row.total {
  font-size: 18px;
  font-weight: bold;
  border-bottom: none;
}

.total-price {
  color: #f56c6c;
}

.submit-section {
  text-align: center;
}

.btn-submit {
  padding: 15px 40px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 18px;
  transition: background-color 0.3s;
}

.btn-submit:hover {
  background-color: #359c6d;
}
</style>