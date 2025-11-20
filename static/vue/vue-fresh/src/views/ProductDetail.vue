<template>
  <div class="product-detail-container">
    <div class="product-content">
      <!-- 商品图片 -->
      <div class="product-image">
        <img :src="product.image || '@/assets/default-product.jpg'" :alt="product.product_name" />
      </div>
      
      <!-- 商品信息 -->
      <div class="product-info">
        <h1 class="product-name">{{ product.product_name }}</h1>
        <p class="product-price">价格：<span class="price">¥{{ product.price }}</span></p>
        <p class="product-stock">库存：{{ product.stock }} 件</p>
        <p class="product-status">状态：<span :class="product.status === 1 ? 'status-available' : 'status-unavailable'">{{ product.status === 1 ? '有货' : '无货' }}</span></p>
        
        <div class="quantity-selector">
          <label>数量：</label>
          <div class="quantity-controls">
            <button @click="decreaseQuantity" :disabled="quantity <= 1" class="qty-btn">-</button>
            <input type="number" v-model.number="quantity" min="1" :max="product.stock" class="qty-input" />
            <button @click="increaseQuantity" :disabled="quantity >= product.stock" class="qty-btn">+</button>
          </div>
        </div>
        
        <div class="action-buttons">
          <button @click="addToCart" class="btn-add-cart">加入购物车</button>
          <button @click="buyNow" class="btn-buy-now">立即购买</button>
        </div>
      </div>
    </div>
    
    <!-- 商品描述 -->
    <div class="product-description">
      <h2>商品详情</h2>
      <p>{{ product.description || '这是一款优质的生鲜产品，保证新鲜美味，营养丰富。' }}</p>
    </div>
  </div>
</template>

<script>
import { productApi, cartApi } from '@/api'
import { getImagePath } from '@/utils/imageHelper'

export default {
  name: 'ProductDetail',
  data() {
    return {
      productId: this.$route.params.id,
      quantity: 1,
      product: {
        product_id: 0,
        product_name: '',
        price: 0,
        stock: 0,
        status: 1,
        image: '@/assets/default-product.jpg',
        description: ''
      }
    }
  },
  methods: {
    async fetchProductDetail() {
      try {
        const response = await productApi.getProductDetail(this.productId)
        if (response.code === 200) {
          // 处理后端返回的数据格式
          const item = response.data
          this.product = {
            product_id: item.productId,
            product_name: item.productName,
            price: item.price,
            stock: item.stock,
            status: item.status,
            image: getImagePath(item.imageUrl), // 使用统一的图片路径处理工具
            description: `这是一款优质的生鲜产品，保证新鲜美味，营养丰富。${item.productName}产自优质产地，经过严格筛选，确保品质上乘。`
          }
        } else {
          console.error('获取商品详情失败:', response.msg)
          // 使用默认数据
          this.useDefaultProduct()
        }
      } catch (error) {
        console.error('获取商品详情出错:', error)
        // 使用默认数据
        this.useDefaultProduct()
      }
    },
    
    useDefaultProduct() {
      this.product = {
        product_id: 1,
        product_name: '红富士苹果',
        price: 12.8,
        stock: 100,
        status: 1,
        image: '@/assets/apple.jpg',
        description: '红富士苹果是一种优质的苹果品种，产自山东烟台地区。果实色泽鲜艳，口感脆甜，汁多味美，富含多种维生素和矿物质，是日常生活中理想的健康水果。'
      }
    },
    
    decreaseQuantity() {
      if (this.quantity > 1) {
        this.quantity--
      }
    },
    increaseQuantity() {
      if (this.quantity < this.product.stock) {
        this.quantity++
      }
    },
    async addToCart() {
      try {
        const response = await cartApi.addToCart(this.product.product_id)
        if (response.code === 200) {
          console.log('添加到购物车成功:', response)
          alert(`已将 ${this.quantity} 件 ${this.product.product_name} 加入购物车`)
        } else {
          console.error('添加到购物车失败:', response.msg)
          alert('添加到购物车失败: ' + response.msg)
        }
      } catch (error) {
        console.error('添加到购物车时发生错误:', error)
        alert('添加到购物车时发生错误: ' + error.message)
      }
    },
    buyNow() {
      // 立即购买逻辑
      console.log('立即购买:', {
        product_id: this.product.product_id,
        quantity: this.quantity
      })
      
      // 构造订单数据
      const orderData = {
        orderItemVoList: [
          {
            productId: this.product.product_id,
            productName: this.product.product_name,
            price: this.product.price,
            quantity: this.quantity,
            imageUrl: this.product.image
          }
        ]
      }
      
      // 跳转到订单确认页面，并传递订单数据
      this.$router.push({
        name: 'Checkout',
        query: { orderData: JSON.stringify(orderData) }
      })
    }
  },
  async mounted() {
    await this.fetchProductDetail()
  },
  
  watch: {
    quantity(newVal) {
      // 确保数量在合理范围内
      if (newVal < 1) {
        this.quantity = 1
      } else if (newVal > this.product.stock) {
        this.quantity = this.product.stock
      }
    }
  }
}
</script>

<style scoped>
.product-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.product-content {
  display: flex;
  gap: 40px;
  margin-bottom: 40px;
}

.product-image {
  flex: 1;
}

.product-image img {
  width: 100%;
  max-width: 500px;
  height: auto;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 28px;
  margin-bottom: 20px;
  color: #333;
}

.product-price {
  font-size: 18px;
  margin-bottom: 15px;
}

.price {
  font-size: 24px;
  color: #f56c6c;
  font-weight: bold;
}

.product-stock, .product-status {
  font-size: 16px;
  margin-bottom: 15px;
}

.status-available {
  color: #42b983;
  font-weight: bold;
}

.status-unavailable {
  color: #f56c6c;
  font-weight: bold;
}

.quantity-selector {
  margin: 25px 0;
  display: flex;
  align-items: center;
}

.quantity-selector label {
  font-size: 18px;
  margin-right: 15px;
}

.quantity-controls {
  display: flex;
  align-items: center;
}

.qty-btn {
  width: 40px;
  height: 40px;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  font-size: 18px;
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
  width: 60px;
  height: 40px;
  text-align: center;
  border: 1px solid #ddd;
  font-size: 16px;
  margin: 0 5px;
}

.action-buttons {
  display: flex;
  gap: 20px;
  margin-top: 30px;
}

.btn-add-cart, .btn-buy-now {
  flex: 1;
  padding: 15px;
  font-size: 18px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.btn-add-cart {
  background-color: #42b983;
  color: white;
}

.btn-add-cart:hover {
  background-color: #359c6d;
}

.btn-buy-now {
  background-color: #409eff;
  color: white;
}

.btn-buy-now:hover {
  background-color: #337ecc;
}

.product-description {
  border-top: 1px solid #eee;
  padding-top: 30px;
}

.product-description h2 {
  margin-bottom: 20px;
  font-size: 24px;
  color: #333;
}

.product-description p {
  font-size: 16px;
  line-height: 1.6;
  color: #666;
}
</style>