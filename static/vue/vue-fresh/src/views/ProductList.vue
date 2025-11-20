<template>
  <div class="product-list-container">
    <!-- 页面标题 -->
    <h1 class="page-title">生鲜商品</h1>
    
    <!-- 搜索框 -->
    <div class="search-bar">
      <input 
        type="text" 
        v-model="searchKeyword" 
        placeholder="请输入商品名称..." 
        @keyup.enter="searchProducts"
        class="search-input"
      />
      <button @click="searchProducts" class="search-button">搜索</button>
    </div>
    
    <!-- 商品列表 -->
    <div class="product-grid">
      <div class="product-card" v-for="product in paginatedProducts" :key="product.product_id">
        <img :src="product.image || '@/assets/default-product.jpg'" :alt="product.product_name" />
        <div class="product-info">
          <h3>{{ product.product_name }}</h3>
          <p class="price">¥{{ product.price }}</p>
          <p class="stock">库存：{{ product.stock }}</p>
          <div class="actions">
            <button @click="viewProduct(product)" class="btn-view">查看详情</button>
            <button @click="addToCart(product)" class="btn-add-cart">加入购物车</button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 分页组件 -->
    <div class="pagination">
      <button 
        @click="prevPage" 
        :disabled="currentPage === 1"
        class="page-btn"
      >
        上一页
      </button>
      
      <span class="page-info">
        第 {{ currentPage }} 页，共 {{ totalPages }} 页
      </span>
      
      <button 
        @click="nextPage" 
        :disabled="currentPage === totalPages"
        class="page-btn"
      >
        下一页
      </button>
    </div>
  </div>
</template>

<script>
import { productApi, cartApi } from '@/api'
import { getImagePath } from '@/utils/imageHelper'

export default {
  name: 'ProductList',
  data() {
    return {
      searchKeyword: '',
      currentPage: 1,
      pageSize: 6,
      allProducts: [],
      filteredProducts: []
    }
  },
  computed: {
    totalPages() {
      return Math.ceil(this.filteredProducts.length / this.pageSize)
    },
    paginatedProducts() {
      const startIndex = (this.currentPage - 1) * this.pageSize
      const endIndex = startIndex + this.pageSize
      return this.filteredProducts.slice(startIndex, endIndex)
    }
  },
  methods: {
    async fetchProducts() {
      try {
        const response = await productApi.getProducts({
          page: 1, // 获取所有商品时不需要分页
          pageSize: 9999 // 获取足够多的商品
        })
        
        if (response.code === 200) {
          // 转换数据格式以匹配前端需求
          this.allProducts = response.data.map(item => ({
            product_id: item.productId,
            product_name: item.productName,
            price: item.price,
            stock: item.stock,
            image: getImagePath(item.imageUrl) // 使用统一的图片路径处理工具
          }))
          // 根据搜索关键字过滤商品
          this.filterProducts()
        } else {
          console.error('获取商品列表失败:', response.msg)
          // 使用默认数据
          this.useDefaultProducts()
        }
      } catch (error) {
        console.error('获取商品列表出错:', error)
        // 使用默认数据
        this.useDefaultProducts()
      }
    },
    
    useDefaultProducts() {
      this.allProducts = [
        {
          product_id: 1,
          product_name: '红富士苹果',
          price: 12.8,
          stock: 100,
          image: '@/assets/apple.jpg'
        },
        {
          product_id: 2,
          product_name: '海南香蕉',
          price: 8.5,
          stock: 80,
          image: '@/assets/banana.jpg'
        },
        {
          product_id: 3,
          product_name: '山东樱桃',
          price: 29.9,
          stock: 50,
          image: '@/assets/cherry.jpg'
        },
        {
          product_id: 4,
          product_name: '进口牛油果',
          price: 15.6,
          stock: 60,
          image: '@/assets/avocado.jpg'
        },
        {
          product_id: 5,
          product_name: '泰国榴莲',
          price: 35.0,
          stock: 30,
          image: '@/assets/products/durian.jpg'
        },
        {
          product_id: 6,
          product_name: '新疆哈密瓜',
          price: 18.8,
          stock: 40,
          image: '@/assets/melon.jpg'
        },
        {
          product_id: 7,
          product_name: '海南椰子',
          price: 12.0,
          stock: 70,
          image: '@/assets/coconut.jpg'
        },
        {
          product_id: 8,
          product_name: '赣南脐橙',
          price: 9.9,
          stock: 120,
          image: '@/assets/orange.jpg'
        },
        {
          product_id: 9,
          product_name: '东北大米',
          price: 25.0,
          stock: 200,
          image: '@/assets/rice.jpg'
        }
      ]
      this.filteredProducts = [...this.allProducts]
    },
    
    searchProducts() {
      this.currentPage = 1
      this.filterProducts()
    },
    
    filterProducts() {
      if (!this.searchKeyword) {
        // 如果没有搜索关键字，则显示所有商品
        this.filteredProducts = [...this.allProducts]
      } else {
        // 根据商品名称过滤商品
        this.filteredProducts = this.allProducts.filter(product => 
          product.product_name.toLowerCase().includes(this.searchKeyword.toLowerCase())
        )
      }
      // 重置到第一页
      this.currentPage = 1
    },
    prevPage() {
      if (this.currentPage > 1) {
        this.currentPage--
      }
    },
    nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++
      }
    },
    viewProduct(product) {
      this.$router.push(`/product/${product.product_id}`)
    },
    async addToCart(product) {
      try {
        const response = await cartApi.addToCart(product.product_id)
        if (response.code === 200) {
          console.log('添加到购物车成功:', response)
          alert(`已将 ${product.product_name} 加入购物车`)
        } else {
          console.error('添加到购物车失败:', response.msg)
          alert('添加到购物车失败: ' + response.msg)
        }
      } catch (error) {
        console.error('添加到购物车时发生错误:', error)
        alert('添加到购物车时发生错误: ' + error.message)
      }
    }
  },
  async mounted() {
    await this.fetchProducts()
  }
}
</script>

<style scoped>
.product-list-container {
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

.search-bar {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

.search-input {
  width: 300px;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px 0 0 4px;
  font-size: 16px;
}

.search-button {
  padding: 12px 24px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 0 4px 4px 0;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.search-button:hover {
  background-color: #359c6d;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 40px;
}

.product-card {
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.product-card img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.product-info {
  padding: 15px;
}

.product-info h3 {
  margin: 0 0 10px;
  font-size: 18px;
}

.price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
  margin: 10px 0;
}

.stock {
  color: #666;
  margin-bottom: 15px;
}

.actions {
  display: flex;
  gap: 10px;
}

.btn-view, .btn-add-cart {
  flex: 1;
  padding: 8px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.btn-view {
  background-color: #409eff;
  color: white;
}

.btn-view:hover {
  background-color: #337ecc;
}

.btn-add-cart {
  background-color: #42b983;
  color: white;
}

.btn-add-cart:hover {
  background-color: #359c6d;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 30px;
}

.page-btn {
  padding: 10px 20px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.page-btn:hover:not(:disabled) {
  background-color: #359c6d;
}

.page-btn:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.page-info {
  font-size: 16px;
  color: #666;
}
</style>