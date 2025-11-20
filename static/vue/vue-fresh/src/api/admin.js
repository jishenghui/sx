// api/admin.js
// 管理员相关API接口文件

import httpRequest from '@/utils/request'
import { getImagePath } from '@/utils/imageHelper'

// 用户管理API
export const userAdminApi = {
  // 获取用户列表
  async getUsers() {
    try {
      const response = await httpRequest.get('/api/user/list')
      return response
    } catch (error) {
      throw new Error(`Get user list failed: ${error.message}`)
    }
  },

  // 添加用户
  async addUser(userData) {
    try {
      const response = await httpRequest.post('/api/user/add', userData)
      return response
    } catch (error) {
      throw new Error(`Add user failed: ${error.message}`)
    }
  },

  // 更新用户
  async updateUser(userData) {
    try {
      const response = await httpRequest.post('/api/user/update', userData)
      return response
    } catch (error) {
      throw new Error(`Update user failed: ${error.message}`)
    }
  },

  // 删除用户
  async deleteUser(userId) {
    try {
      const response = await httpRequest.post('/api/user/delete', null, {
        params: { id: userId }
      })
      return response
    } catch (error) {
      throw new Error(`Delete user failed: ${error.message}`)
    }
  }
}

// 商品管理API
export const productAdminApi = {
  // 获取商品列表
  async getProducts() {
    try {
      const response = await httpRequest.get('/api/product/list')
      return response
    } catch (error) {
      throw new Error(`Get product list failed: ${error.message}`)
    }
  },

  // 添加商品
  async addProduct(productData) {
    try {
      const response = await httpRequest.post('/api/product/add', productData)
      return response
    } catch (error) {
      throw new Error(`Add product failed: ${error.message}`)
    }
  },

  // 更新商品
  async updateProduct(productData) {
    try {
      const response = await httpRequest.post('/api/product/update', productData)
      return response
    } catch (error) {
      throw new Error(`Update product failed: ${error.message}`)
    }
  },

  // 删除商品
  async deleteProduct(productId) {
    try {
      const response = await httpRequest.post('/api/product/delete', null, {
        params: { id: productId }
      })
      return response
    } catch (error) {
      throw new Error(`Delete product failed: ${error.message}`)
    }
  },

  // 上传商品图片
  async uploadImage(file) {
    try {
      const response = await httpRequest.post('/api/static/images/upload/cover', file)
      return response
    } catch (error) {
      throw new Error(`Upload product image failed: ${error.message}`)
    }
  }
}

// 订单管理API
export const orderAdminApi = {
  // 获取订单列表
  async getOrders() {
    try {
      const response = await httpRequest.get('/api/order/list')
      return response
    } catch (error) {
      throw new Error(`Get order list failed: ${error.message}`)
    }
  },

  // 更新订单
  async updateOrder(orderData) {
    try {
      const response = await httpRequest.post('/api/order/update', orderData)
      return response
    } catch (error) {
      throw new Error(`Update order failed: ${error.message}`)
    }
  },

  // 删除订单
  async deleteOrder(orderId) {
    try {
      const response = await httpRequest.post('/api/order/delete', null, {
        params: { id: orderId }
      })
      return response
    } catch (error) {
      throw new Error(`Delete order failed: ${error.message}`)
    }
  }
}

export default {
  userAdminApi,
  productAdminApi,
  orderAdminApi
}