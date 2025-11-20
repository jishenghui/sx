// api/index.js
// API接口文件
import httpRequest from '@/utils/request'

// 用户相关API
export const userApi = {
  // 用户登录
  async login(username, password, role) {
    try {
      const response = await httpRequest.post('/api/user/login', { username, password, role })
      // 根据后端AjaxJson格式处理响应
      if (response.data.code === 200) {
        // 登录成功，保存用户信息
        const userInfo = {
          ...response.data.data,
          username: username // 确保用户名被正确保存
        };
        httpRequest.setUserInfo(userInfo, true)
        return { success: true, data: userInfo, message: response.data.msg }
      } else {
        return { success: false, message: response.data.msg }
      }
    } catch (error) {
      throw new Error(`Login failed: ${error.message}`)
    }
  },
  
  // 用户注册
  async register(username, password) {
    try {
      const response = await httpRequest.post('/api/user/register', { username, password })
      // 根据后端AjaxJson格式处理响应
      if (response.data.code === 200) {
        return { success: true, message: response.data.msg }
      } else {
        return { success: false, message: response.data.msg }
      }
    } catch (error) {
      throw new Error(`Registration failed: ${error.message}`)
    }
  },
  
  // 获取用户信息
  async getUserInfo() {
    try {
      const response = await httpRequest.get('/api/user/info')
      // 根据后端AjaxJson格式处理响应
      if (response.data.code === 200) {
        return { success: true, data: response.data.data, message: response.data.msg }
      } else {
        return { success: false, message: response.data.msg }
      }
    } catch (error) {
      throw new Error(`Get user info failed: ${error.message}`)
    }
  },
  
  // 更新用户信息
  async updateUserInfo(userInfo) {
    try {
      const response = await httpRequest.post('/api/user/myUpdate', userInfo)
      // 根据后端AjaxJson格式处理响应
      if (response.data.code === 200) {
        // 更新成功，更新本地用户信息
        httpRequest.setUserInfo(response.data.data, true)
        return { success: true, data: response.data.data, message: response.data.msg }
      } else {
        return { success: false, message: response.data.msg }
      }
    } catch (error) {
      throw new Error(`Update user info failed: ${error.message}`)
    }
  },
  
  // 修改密码
  async changePassword(oldPassword, newPassword) {
    try {
      const response = await httpRequest.post('/api/user/updatePassword', null, {
        headers: httpRequest.getHeaders(),
        params: {
          oldPassword: oldPassword,
          newPassword: newPassword
        }
      })
      
      // 根据后端AjaxJson格式处理响应
      if (response.data.code === 200) {
        return { success: true, message: response.data.msg }
      } else {
        return { success: false, message: response.data.msg }
      }
    } catch (error) {
      throw new Error(`Change password failed: ${error.message}`)
    }
  },
  
  // 用户登出
  async logout() {
    try {
      const response = await httpRequest.post('/api/user/logout')
      // 清除本地用户信息
      httpRequest.clearToken()
      httpRequest.clearUserInfo()
      
      // 根据后端AjaxJson格式处理响应
      if (response.data.code === 200) {
        return { success: true, message: response.data.msg }
      } else {
        return { success: false, message: response.data.msg }
      }
    } catch (error) {
      // 即使后端调用失败，也要清除本地信息
      httpRequest.clearToken()
      httpRequest.clearUserInfo()
      throw new Error(`Logout failed: ${error.message}`)
    }
  }
}

// 商品相关API
export const productApi = {
  // 获取首页轮播图商品（随机3个）
  async getCarouselProducts() {
    try {
      const response = await httpRequest.get('/api/product/index3')
      return response.data
    } catch (error) {
      throw new Error(`Get carousel products failed: ${error.message}`)
    }
  },
  
  // 获取首页展示商品（随机6个）
  async getFeaturedProducts() {
    try {
      const response = await httpRequest.get('/api/product/index6')
      return response.data
    } catch (error) {
      throw new Error(`Get featured products failed: ${error.message}`)
    }
  },
  
  // 获取商品列表
  async getProducts(page = 1, pageSize = 6, keyword = '') {
    try {
      const params = { page, pageSize }
      if (keyword) {
        params.keyword = keyword
      }
      const response = await httpRequest.get('/api/product/list', params)
      return response.data
    } catch (error) {
      throw new Error(`Get products failed: ${error.message}`)
    }
  },
  
  // 获取商品详情
  async getProductDetail(productId) {
    try {
      const response = await httpRequest.get(`/api/product/info?id=${productId}`)
      return response.data
    } catch (error) {
      throw new Error(`Get product detail failed: ${error.message}`)
    }
  },
  
  // 管理员添加商品
  async addProduct(productData) {
    try {
      const response = await httpRequest.post('/api/products', productData)
      return response.data
    } catch (error) {
      throw new Error(`Add product failed: ${error.message}`)
    }
  },
  
  // 管理员更新商品
  async updateProduct(productId, productData) {
    try {
      const response = await httpRequest.put(`/api/products/${productId}`, productData)
      return response.data
    } catch (error) {
      throw new Error(`Update product failed: ${error.message}`)
    }
  },
  
  // 管理员删除商品
  async deleteProduct(productId) {
    try {
      const response = await httpRequest.delete(`/api/products/${productId}`)
      return response.data
    } catch (error) {
      throw new Error(`Delete product failed: ${error.message}`)
    }
  }
}

// 购物车相关API
export const cartApi = {
  // 获取购物车列表
  async getCart() {
    try {
      const response = await httpRequest.get('/api/cart/getCart')
      return response.data
    } catch (error) {
      throw new Error(`Get cart failed: ${error.message}`)
    }
  },
  
  // 添加到购物车
  async addToCart(productId) {
    try {
      const response = await httpRequest.post('/api/cart/addCart', null, {
        params: { productId: productId }
      })
      return response.data
    } catch (error) {
      throw new Error(`Add to cart failed: ${error.message}`)
    }
  },
  
  // 减少购物车商品
  async reduceCartItem(productId) {
    try {
      const response = await httpRequest.post('/api/cart/reduceCart', null, {
        params: { productId: productId }
      })
      return response.data
    } catch (error) {
      throw new Error(`Reduce cart item failed: ${error.message}`)
    }
  },
  
  // 删除购物车项
  async deleteCartItem(productId) {
    try {
      const response = await httpRequest.post('/api/cart/deleteCart', null, {
        params: { productId: productId }
      })
      return response.data
    } catch (error) {
      throw new Error(`Delete cart item failed: ${error.message}`)
    }
  }
}

// 订单相关API
export const orderApi = {
  // 创建订单
  async createOrder(products) {
    try {
      const response = await httpRequest.post('/api/order/init', products)
      return response.data
    } catch (error) {
      throw new Error(`Create order failed: ${error.message}`)
    }
  },
  
  // 支付成功
  async paySuccess(orderId) {
    try {
      const response = await httpRequest.post('/api/order/paySuccess', null, {
        params: { orderId: orderId }
      })
      return response.data
    } catch (error) {
      throw new Error(`Pay success failed: ${error.message}`)
    }
  },
  
  // 获取用户订单列表
  async getUserOrders() {
    try {
      const response = await httpRequest.get('/api/order/getPersonalOrder')
      return response.data
    } catch (error) {
      throw new Error(`Get user orders failed: ${error.message}`)
    }
  },
  
  // 获取订单详情
  async getOrderDetail(orderId) {
    try {
      const response = await httpRequest.get(`/api/order/getByOrderId?orderId=${orderId}`)
      return response.data
    } catch (error) {
      throw new Error(`Get order detail failed: ${error.message}`)
    }
  },
  
  // 管理员获取所有订单
  async getAllOrders() {
    try {
      const response = await httpRequest.get('/api/admin/orders')
      return response.data
    } catch (error) {
      throw new Error(`Get all orders failed: ${error.message}`)
    }
  },
  
  // 管理员更新订单状态
  async updateOrderStatus(orderId, status) {
    try {
      const response = await httpRequest.put(`/api/admin/orders/${orderId}/status`, { status })
      return response.data
    } catch (error) {
      throw new Error(`Update order status failed: ${error.message}`)
    }
  }
}