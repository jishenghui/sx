// utils/api-example.js
// 使用全局请求类的示例

import httpRequest from './request'

// 用户API
export const userApi = {
  // 用户登录
  async login(username, password, remember = false) {
    try {
      const response = await httpRequest.post('/api/login', { username, password })
      if (response.data.success) {
        // 保存token和用户信息
        httpRequest.setToken(response.data.data.token, remember)
        httpRequest.setUserInfo(response.data.data, remember)
      }
      return response.data
    } catch (error) {
      throw new Error(`Login failed: ${error.message}`)
    }
  },

  // 用户注册
  async register(username, password) {
    try {
      const response = await httpRequest.post('/api/register', { username, password })
      if (response.data.success) {
        // 保存token和用户信息
        httpRequest.setToken(response.data.data.token, false)
        httpRequest.setUserInfo(response.data.data, false)
      }
      return response.data
    } catch (error) {
      throw new Error(`Registration failed: ${error.message}`)
    }
  },

  // 获取用户信息
  async getUserInfo() {
    try {
      const response = await httpRequest.get('/api/user/info')
      return response.data
    } catch (error) {
      throw new Error(`Get user info failed: ${error.message}`)
    }
  },

  // 更新用户信息
  async updateUserInfo(userInfo) {
    try {
      const response = await httpRequest.put('/api/user/info', userInfo)
      return response.data
    } catch (error) {
      throw new Error(`Update user info failed: ${error.message}`)
    }
  },

  // 用户登出
  async logout() {
    try {
      // 调用后端登出接口
      await httpRequest.post('/api/logout')
    } catch (error) {
      console.warn('Logout API call failed:', error)
    } finally {
      // 清除本地token和用户信息
      httpRequest.clearToken()
      httpRequest.clearUserInfo()
    }
  }
}

// 商品API
export const productApi = {
  // 获取商品列表
  async getProducts(page = 1, pageSize = 10, keyword = '') {
    try {
      const params = { page, pageSize }
      if (keyword) {
        params.keyword = keyword
      }
      const response = await httpRequest.get('/api/products', params)
      return response.data
    } catch (error) {
      throw new Error(`Get products failed: ${error.message}`)
    }
  },

  // 获取商品详情
  async getProductDetail(productId) {
    try {
      const response = await httpRequest.get(`/api/products/${productId}`)
      return response.data
    } catch (error) {
      throw new Error(`Get product detail failed: ${error.message}`)
    }
  }
}

// 购物车API
export const cartApi = {
  // 获取购物车列表
  async getCart() {
    try {
      const response = await httpRequest.get('/api/cart')
      return response.data
    } catch (error) {
      throw new Error(`Get cart failed: ${error.message}`)
    }
  },

  // 添加到购物车
  async addToCart(productId, quantity) {
    try {
      const response = await httpRequest.post('/api/cart', { productId, quantity })
      return response.data
    } catch (error) {
      throw new Error(`Add to cart failed: ${error.message}`)
    }
  },

  // 更新购物车项
  async updateCartItem(cartId, quantity) {
    try {
      const response = await httpRequest.put(`/api/cart/${cartId}`, { quantity })
      return response.data
    } catch (error) {
      throw new Error(`Update cart item failed: ${error.message}`)
    }
  },

  // 删除购物车项
  async deleteCartItem(cartId) {
    try {
      const response = await httpRequest.delete(`/api/cart/${cartId}`)
      return response.data
    } catch (error) {
      throw new Error(`Delete cart item failed: ${error.message}`)
    }
  }
}

// 订单API
export const orderApi = {
  // 创建订单
  async createOrder(orderData) {
    try {
      const response = await httpRequest.post('/api/orders', orderData)
      return response.data
    } catch (error) {
      throw new Error(`Create order failed: ${error.message}`)
    }
  },

  // 获取用户订单列表
  async getUserOrders() {
    try {
      const response = await httpRequest.get('/api/orders')
      return response.data
    } catch (error) {
      throw new Error(`Get user orders failed: ${error.message}`)
    }
  },

  // 获取订单详情
  async getOrderDetail(orderId) {
    try {
      const response = await httpRequest.get(`/api/orders/${orderId}`)
      return response.data
    } catch (error) {
      throw new Error(`Get order detail failed: ${error.message}`)
    }
  }
}

export default {
  userApi,
  productApi,
  cartApi,
  orderApi
}