<template>
  <div class="home-container">
    <!-- 轮播图 -->
    <div class="carousel-container">
      <div class="carousel-wrapper">
        <div class="carousel-slides" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
          <div class="carousel-slide" v-for="(slide, index) in slides" :key="index">
            <img :src="slide.image" :alt="slide.title" class="carousel-image" />
            <div class="carousel-caption">
              <h2>{{ slide.title }}</h2>
              <p>{{ slide.description }}</p>
            </div>
          </div>
        </div>
      </div>
      <div class="carousel-indicators">
        <button 
          v-for="(slide, index) in slides" 
          :key="index"
          :class="{ active: currentIndex === index }"
          @click="goToSlide(index)"
          class="indicator-button"
        ></button>
      </div>
      <button @click="prevSlide" class="carousel-control prev">
        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="currentColor" viewBox="0 0 16 16">
          <path fill-rule="evenodd" d="M11.354 1.646a.5.5 0 0 1 0 .708L5.707 8l5.647 5.646a.5.5 0 0 1-.708.708l-6-6a.5.5 0 0 1 0-.708l6-6a.5.5 0 0 1 .708 0z"/>
        </svg>
      </button>
      <button @click="nextSlide" class="carousel-control next">
        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="currentColor" viewBox="0 0 16 16">
          <path fill-rule="evenodd" d="M4.646 1.646a.5.5 0 0 1 .708 0l6 6a.5.5 0 0 1 0 .708l-6 6a.5.5 0 0 1-.708-.708L10.293 8 4.646 2.354a.5.5 0 0 1 0-.708z"/>
        </svg>
      </button>
    </div>
    
    <!-- 热门商品 -->
    <div class="featured-products">
      <h2 class="section-title">热门商品</h2>
      <div class="products-grid">
        <div 
          class="product-card" 
          v-for="product in featuredProducts" 
          :key="product.product_id"
          @click="goToProductDetail(product.product_id)"
        >
          <img :src="product.image" :alt="product.product_name" class="product-image" />
          <div class="product-info">
            <h3 class="product-name">{{ product.product_name }}</h3>
            <p class="product-price">¥{{ product.price }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { userApi, productApi } from '@/api'
import { getImagePath } from '@/utils/imageHelper'

export default {
  name: 'Home',
  data() {
    return {
      currentIndex: 0,
      slides: [],
      featuredProducts: []
    }
  },
  methods: {
    async fetchCarouselProducts() {
      try {
        const response = await productApi.getCarouselProducts()
        if (response.code === 200) {
          // 转换数据格式以匹配前端需求
          this.slides = response.data.map(product => ({
            product_id: product.productId,
            image: getImagePath(product.imageUrl), // 使用统一的图片路径处理工具
            title: product.productName,
            description: `${product.productName}，新鲜优质`
          }))
        }
      } catch (error) {
        console.error('获取轮播图商品失败:', error)
        // 出错时使用默认数据
        this.slides = [
          {
            image: '@/assets/products/apple.jpg',
            title: '新鲜苹果',
            description: '红富士苹果，脆甜多汁'
          },
          {
            image: '@/assets/products/banana.jpg',
            title: '优质香蕉',
            description: '海南香蕉，香甜软糯'
          },
          {
            image: '@/assets/products/cherry.jpg',
            title: '大樱桃',
            description: '山东大樱桃，颗颗饱满'
          }
        ]
      }
    },
    
    async fetchFeaturedProducts() {
      try {
        const response = await productApi.getFeaturedProducts()
        if (response.code === 200) {
          // 转换数据格式以匹配前端需求
          this.featuredProducts = response.data.map(product => ({
            product_id: product.productId,
            product_name: product.productName,
            price: product.price,
            image: getImagePath(product.imageUrl) // 使用统一的图片路径处理工具
          }))
        }
      } catch (error) {
        console.error('获取首页展示商品失败:', error)
        // 出错时使用默认数据
        this.featuredProducts = [
          { product_id: 1, product_name: '红富士苹果', price: 12.8, image: '@/assets/products/apple.jpg' },
          { product_id: 2, product_name: '海南香蕉', price: 8.5, image: '@/assets/products/banana.jpg' },
          { product_id: 3, product_name: '山东樱桃', price: 29.9, image: '@/assets/products/cherry.jpg' },
          { product_id: 4, product_name: '赣南脐橙', price: 9.9, image: '@/assets/products/orange.jpg' },
          { product_id: 5, product_name: '东北大米', price: 5.5, image: '@/assets/products/rice.jpg' },
          { product_id: 6, product_name: '内蒙古牛肉', price: 68.0, image: '@/assets/products/beef.jpg' }
        ]
      }
    },
    
    goToSlide(index) {
      this.currentIndex = index
    },
    prevSlide() {
      this.currentIndex = (this.currentIndex - 1 + this.slides.length) % this.slides.length
    },
    nextSlide() {
      this.currentIndex = (this.currentIndex + 1) % this.slides.length
    },
    goToProductDetail(productId) {
      this.$router.push(`/product/${productId}`)
    }
  },
  async mounted() {
    // 获取轮播图和首页展示商品数据
    await this.fetchCarouselProducts()
    await this.fetchFeaturedProducts()
    
    // 自动轮播
    this.carouselInterval = setInterval(() => {
      this.nextSlide()
    }, 5000)
  },
  beforeUnmount() {
    // 清除定时器
    if (this.carouselInterval) {
      clearInterval(this.carouselInterval)
    }
  }
}
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.user-welcome {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f8f9fa;
  padding: 10px 20px;
  border-radius: 5px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.user-welcome span {
  font-size: 18px;
  font-weight: 500;
  color: #333;
}

.logout-button {
  background-color: #dc3545;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.logout-button:hover {
  background-color: #c82333;
}

/* 轮播图样式 */
.carousel-container {
  position: relative;
  width: 100%;
  height: 400px;
  overflow: hidden;
  border-radius: 10px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 40px;
}

.carousel-wrapper {
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.carousel-slides {
  display: flex;
  width: 100%;
  height: 100%;
  transition: transform 0.5s ease-in-out;
}

.carousel-slide {
  position: relative;
  min-width: 100%;
  height: 100%;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  padding: 20px;
  text-align: center;
}

.carousel-caption h2 {
  font-size: 28px;
  margin: 0 0 10px;
}

.carousel-caption p {
  font-size: 18px;
  margin: 0;
}

.carousel-indicators {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 10px;
}

.indicator-button {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.5);
  border: none;
  cursor: pointer;
  transition: background-color 0.3s;
}

.indicator-button.active,
.indicator-button:hover {
  background-color: white;
}

.carousel-control {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(0, 0, 0, 0.3);
  color: white;
  border: none;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.3s;
}

.carousel-control:hover {
  background: rgba(0, 0, 0, 0.5);
}

.carousel-control.prev {
  left: 20px;
}

.carousel-control.next {
  right: 20px;
}

/* 热门商品样式 */
.section-title {
  text-align: center;
  font-size: 28px;
  margin-bottom: 30px;
  color: #333;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 30px;
  margin-bottom: 40px;
}

.product-card {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.product-info {
  padding: 15px;
}

.product-name {
  font-size: 18px;
  margin: 0 0 10px;
  color: #333;
}

.product-price {
  font-size: 20px;
  font-weight: bold;
  color: #42b983;
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .carousel-container {
    height: 250px;
  }
  
  .carousel-caption h2 {
    font-size: 20px;
  }
  
  .carousel-caption p {
    font-size: 14px;
  }
  
  .carousel-control {
    width: 40px;
    height: 40px;
  }
  
  .products-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
  
  .section-title {
    font-size: 24px;
  }
}

@media (max-width: 480px) {
  .products-grid {
    grid-template-columns: 1fr;
  }
  
  .home-container {
    padding: 0 10px;
  }
}
</style>