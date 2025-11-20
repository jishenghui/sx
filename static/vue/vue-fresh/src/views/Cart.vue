<template>
  <div class="cart-container">
    <h1 class="page-title">购物车</h1>
    
    <div class="cart-content" v-if="cartItems.length > 0">
      <!-- 购物车商品列表 -->
      <div class="cart-items">
        <div class="cart-item" v-for="(item, index) in cartItems" :key="item.product_id">
          <div class="item-checkbox">
            <input 
              type="checkbox" 
              :value="index" 
              v-model="selectedItems"
            />
          </div>
          
          <div class="item-image">
            <img :src="item.image || '@/assets/default-product.jpg'" :alt="item.product_name" />
          </div>
          
          <div class="item-details">
            <h3>{{ item.product_name }}</h3>
            <p class="item-price">¥{{ item.price }}</p>
          </div>
          
          <div class="item-quantity">
            <div class="quantity-controls">
              <button @click="decreaseQuantity(index)" :disabled="item.quantity <= 1" class="qty-btn">-</button>
              <input 
                type="number" 
                v-model.number="item.quantity" 
                min="1" 
                class="qty-input" 
                @change="updateQuantity(item)"
              />
              <button @click="increaseQuantity(index)" class="qty-btn">+</button>
            </div>
          </div>
          
          <div class="item-total">
            ¥{{ item.total_price.toFixed(2) }}
          </div>
          
          <div class="item-actions">
            <button @click="removeItem(index)" class="btn-remove">删除</button>
          </div>
        </div>
      </div>
      
      <!-- 结算区域 -->
      <div class="cart-summary">
        <div class="summary-content">
          <div class="select-all">
            <input 
              type="checkbox" 
              :checked="selectedItems.length === cartItems.length && cartItems.length > 0" 
              @change="toggleSelectAll"
              id="select-all"
            />
            <label for="select-all">全选</label>
          </div>
          
          <div class="summary-info">
            <p>已选择 {{ selectedItems.length }} 件商品</p>
            <p class="total-price">总价：<span>¥{{ totalPrice.toFixed(2) }}</span></p>
          </div>
          
          <button @click="checkout" class="btn-checkout" :disabled="selectedItems.length === 0">
            去结算
          </button>
        </div>
      </div>
    </div>
    
    <!-- 空购物车 -->
    <div class="empty-cart" v-else>
      <p>购物车为空</p>
      <router-link to="/products" class="btn-go-shopping">去逛逛</router-link>
    </div>
  </div>
</template>

<script>
import { cartApi } from '@/api'
import { getImagePath } from '@/utils/imageHelper'

export default {
  name: 'Cart',
  data() {
    return {
      cartItems: [],
      selectedItems: [],
      loading: false
    }
  },
  computed: {
    totalPrice() {
      return this.cartItems
        .filter((item, index) => this.selectedItems.includes(index))
        .reduce((total, item) => total + (item.price * item.quantity), 0)
    }
  },
  async mounted() {
    await this.fetchCartItems()
  },
  methods: {
    async fetchCartItems() {
      this.loading = true
      try {
        const response = await cartApi.getCart()
        if (response.code === 200) {
          // 根据新的后端返回数据结构进行转换
          this.cartItems = response.data.productCartVoList.map(item => ({
            product_id: item.productId,
            product_name: item.productName || '未知商品',
            price: item.price || 0,
            quantity: item.quantity,
            // 使用getImagePath处理图片路径，参考首页的实现
            image: getImagePath(item.imageUrl) || '@/assets/default-product.jpg',
            // 计算单项总价
            total_price: item.totalPrice || (item.price * item.quantity)
          }))
          // 默认全选
          this.selectedItems = this.cartItems.map((item, index) => index)
        } else {
          console.error('获取购物车失败:', response.msg)
        }
      } catch (error) {
        console.error('获取购物车失败:', error)
      } finally {
        this.loading = false
      }
    },
    toggleSelectAll(event) {
      if (event.target.checked) {
        this.selectedItems = this.cartItems.map((item, index) => index)
      } else {
        this.selectedItems = []
      }
    },
    async decreaseQuantity(index) {
      if (this.cartItems[index].quantity > 1) {
        this.cartItems[index].quantity--
        await this.updateCartItem(index)
      }
    },
    async increaseQuantity(index) {
      this.cartItems[index].quantity++
      await this.updateCartItem(index)
    },
    async updateQuantity(item) {
      // 确保数量在合理范围内
      if (item.quantity < 1) {
        item.quantity = 1
      }
      // 更新对应索引的项目
      const index = this.cartItems.indexOf(item)
      if (index > -1) {
        await this.updateCartItem(index)
      }
    },
    async updateCartItem(index) {
      const item = this.cartItems[index]
      // 更新购物车项逻辑
      try {
        // 先清空该商品的购物车项
        await cartApi.deleteCartItem(item.product_id)
        
        // 然后重新添加指定数量的商品到购物车
        for (let i = 0; i < item.quantity; i++) {
          await cartApi.addToCart(item.product_id)
        }
        
        console.log('更新购物车项成功:', item)
        // 更新总价
        item.total_price = item.price * item.quantity
      } catch (error) {
        console.error('更新购物车项失败:', error)
      }
    },
    async removeItem(index) {
      const item = this.cartItems[index]
      try {
        const response = await cartApi.deleteCartItem(item.product_id)
        if (response.code === 200) {
          this.cartItems.splice(index, 1)
          // 同时从选中列表中移除
          const selectedIndex = this.selectedItems.indexOf(index)
          if (selectedIndex > -1) {
            this.selectedItems.splice(selectedIndex, 1)
          }
          // 更新剩余项目的索引
          this.selectedItems = this.selectedItems.map(idx => idx > index ? idx - 1 : idx)
          console.log('删除购物车项成功:', item.product_id)
        } else {
          console.error('删除购物车项失败:', response.msg)
        }
      } catch (error) {
        console.error('删除购物车项失败:', error)
      }
    },
    async addToCart(productId, quantity = 1) {
      try {
        // 先添加商品到购物车
        const addResponse = await cartApi.addToCart(productId)
        if (addResponse.code === 200) {
          console.log('添加到购物车成功')
          // 如果需要添加多个数量，则逐个增加
          if (quantity > 1) {
            for (let i = 1; i < quantity; i++) {
              await cartApi.addToCart(productId)
            }
          }
          // 重新获取购物车数据
          await this.fetchCartItems()
        } else {
          console.error('添加到购物车失败:', addResponse.msg)
        }
      } catch (error) {
        console.error('添加到购物车失败:', error)
      }
    },
    checkout() {
      // 结算逻辑
      const selectedItems = this.cartItems.filter((item, index) => this.selectedItems.includes(index))
      console.log('结算商品:', selectedItems)
      
      // 获取选中的商品
      const selectedProducts = this.selectedItems.map(index => {
        const item = this.cartItems[index]
        return {
          productId: item.product_id,
          productName: item.product_name,
          price: item.price,
          quantity: item.quantity,
          imageUrl: item.image,
          totalPrice: item.total_price
        }
      })
      
      // 构造订单数据
      const orderData = {
        orderItemVoList: selectedProducts
      }
      
      // 跳转到订单确认页面，并传递订单数据
      this.$router.push({
        name: 'Checkout',
        query: { orderData: JSON.stringify(orderData) }
      })
    }
  }
}
</script>

<style scoped>
.cart-container {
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

.cart-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.cart-items {
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.cart-item:last-child {
  border-bottom: none;
}

.item-checkbox {
  margin-right: 20px;
}

.item-image {
  width: 80px;
  height: 80px;
  margin-right: 20px;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 4px;
}

.item-details {
  flex: 2;
}

.item-details h3 {
  margin: 0 0 10px;
  font-size: 18px;
}

.item-price {
  margin: 0;
  font-size: 16px;
  color: #f56c6c;
  font-weight: bold;
}

.item-quantity {
  flex: 1;
}

.quantity-controls {
  display: flex;
  align-items: center;
}

.qty-btn {
  width: 30px;
  height: 30px;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.qty-btn:hover:not(:disabled) {
  background-color: #e0e0e0;
}

.qty-btn:disabled {
  background-color: #f5f5f5;
  cursor: not-allowed;
  opacity: 0.5;
}

.qty-input {
  width: 50px;
  height: 30px;
  text-align: center;
  border: 1px solid #ddd;
  font-size: 16px;
  margin: 0 5px;
}

.item-total {
  flex: 1;
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
  text-align: center;
}

.item-actions {
  width: 80px;
  text-align: center;
}

.btn-remove {
  padding: 8px 16px;
  background-color: #f56c6c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.btn-remove:hover {
  background-color: #e45c5c;
}

.cart-summary {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 20px;
  background-color: #f9f9f9;
}

.summary-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.select-all {
  display: flex;
  align-items: center;
  gap: 10px;
}

.select-all label {
  font-size: 16px;
}

.summary-info {
  text-align: right;
}

.summary-info p {
  margin: 5px 0;
  font-size: 16px;
}

.total-price {
  font-size: 20px;
  font-weight: bold;
}

.total-price span {
  color: #f56c6c;
}

.btn-checkout {
  padding: 15px 30px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 18px;
  transition: background-color 0.3s;
}

.btn-checkout:hover:not(:disabled) {
  background-color: #359c6d;
}

.btn-checkout:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.empty-cart {
  text-align: center;
  padding: 60px 0;
}

.empty-cart p {
  font-size: 24px;
  color: #999;
  margin-bottom: 30px;
}

.btn-go-shopping {
  padding: 12px 24px;
  background-color: #42b983;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-size: 18px;
  transition: background-color 0.3s;
}

.btn-go-shopping:hover {
  background-color: #359c6d;
}
</style>