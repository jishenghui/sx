// utils/request.js
// 全局请求类，处理HTTP请求和会话管理

class HttpRequest {
  constructor(baseURL = '') {
    this.baseURL = baseURL
    // 存储请求拦截器和响应拦截器
    this.interceptors = {
      request: [],
      response: []
    }
  }

  // 获取完整的URL
  getFullURL(url) {
    if (url.startsWith('http')) {
      return url
    }
    return this.baseURL + url
  }

  // 获取请求头
  getHeaders() {
    const headers = {
      'Content-Type': 'application/json'
    }

    // 如果有token，添加到请求头
    const token = this.getToken()
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }

    return headers
  }

  // 获取token
  getToken() {
    return localStorage.getItem('token') || sessionStorage.getItem('token') || ''
  }

  // 设置token
  setToken(token, remember = false) {
    if (remember) {
      localStorage.setItem('token', token)
    } else {
      sessionStorage.setItem('token', token)
    }
  }

  // 清除token
  clearToken() {
    localStorage.removeItem('token')
    sessionStorage.removeItem('token')
  }

  // 获取用户信息
  getUserInfo() {
    const userInfo = localStorage.getItem('userInfo') || sessionStorage.getItem('userInfo')
    return userInfo ? JSON.parse(userInfo) : null
  }

  // 设置用户信息
  setUserInfo(userInfo, remember = false) {
    if (remember) {
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    } else {
      sessionStorage.setItem('userInfo', JSON.stringify(userInfo))
    }
  }

  // 清除用户信息
  clearUserInfo() {
    localStorage.removeItem('userInfo')
    sessionStorage.removeItem('userInfo')
  }

  // 添加请求拦截器
  addRequestInterceptor(interceptor) {
    this.interceptors.request.push(interceptor)
  }

  // 添加响应拦截器
  addResponseInterceptor(interceptor) {
    this.interceptors.response.push(interceptor)
  }

  // 执行请求拦截器
  runRequestInterceptors(config) {
    let interceptedConfig = { ...config }
    for (const interceptor of this.interceptors.request) {
      interceptedConfig = interceptor(interceptedConfig)
    }
    return interceptedConfig
  }

  // 执行响应拦截器
  runResponseInterceptors(response, config) {
    let interceptedResponse = response
    for (const interceptor of this.interceptors.response) {
      interceptedResponse = interceptor(interceptedResponse, config)
    }
    return interceptedResponse
  }

  // 通用请求方法
  async request(url, options = {}) {
    const config = {
      method: 'GET',
      headers: this.getHeaders(),
      ...options
    }

    // 执行请求拦截器
    const interceptedConfig = this.runRequestInterceptors(config)

    // 构建完整URL
    const fullURL = this.getFullURL(url)

    try {
      // 发送请求
      const response = await fetch(fullURL, {
        ...interceptedConfig,
        headers: {
          ...interceptedConfig.headers
        }
      })

      // 解析响应
      let data
      const contentType = response.headers.get('content-type')
      if (contentType && contentType.includes('application/json')) {
        data = await response.json()
      } else {
        data = await response.text()
      }

      const result = {
        data,
        status: response.status,
        statusText: response.statusText,
        headers: response.headers
      }

      // 执行响应拦截器
      return this.runResponseInterceptors(result, config)
    } catch (error) {
      throw new Error(`Request failed: ${error.message}`)
    }
  }

  // GET请求
  async get(url, params = {}, options = {}) {
    const queryString = new URLSearchParams(params).toString()
    const fullURL = queryString ? `${url}?${queryString}` : url
    return this.request(fullURL, { method: 'GET', ...options })
  }

  // POST请求
  async post(url, data, options = {}) {
    let fullURL = url;
    
    // 处理查询参数
    if (options.params) {
      const queryString = new URLSearchParams(options.params).toString();
      fullURL = queryString ? `${url}?${queryString}` : url;
      // 从options中移除params，避免传递给fetch
      const { params, ...restOptions } = options;
      options = restOptions;
    }
    
    // 处理FormData特殊情况
    let body;
    let headers = { ...options.headers };
    
    if (data instanceof FormData) {
      // 对于FormData，不要设置Content-Type，让浏览器自动设置
      body = data;
      // 删除Content-Type以便浏览器自动设置boundary
      delete headers['Content-Type'];
    } else {
      // 默认情况，将数据转换为JSON
      body = JSON.stringify(data);
      // 确保设置了正确的Content-Type
      if (!headers['Content-Type']) {
        headers['Content-Type'] = 'application/json';
      }
    }
    
    return this.request(fullURL, {
      method: 'POST',
      body: body,
      headers: headers,
      ...options
    })
  }

  // PUT请求
  async put(url, data, options = {}) {
    return this.request(url, {
      method: 'PUT',
      body: JSON.stringify(data),
      ...options
    })
  }

  // DELETE请求
  async delete(url, options = {}) {
    return this.request(url, {
      method: 'DELETE',
      ...options
    })
  }

  // 登录
  async login(username, password, remember = false) {
    try {
      const response = await this.post('/api/login', { username, password })
      
      if (response.data.success) {
        // 保存token和用户信息
        this.setToken(response.data.data.token, remember)
        this.setUserInfo(response.data.data, remember)
      }
      
      return response.data
    } catch (error) {
      throw new Error(`Login failed: ${error.message}`)
    }
  }

  // 登出
  async logout() {
    try {
      // 调用后端登出接口（如果有的话）
      await this.post('/api/user/logout')
    } catch (error) {
      console.warn('Logout API call failed:', error)
    } finally {
      // 清除本地token和用户信息
      this.clearToken()
      this.clearUserInfo()
    }
  }

  // 检查是否已登录
  isLoggedIn() {
    // 首先检查token
    const token = this.getToken()
    console.log('检查登录状态，token:', token)
    
    // 如果有token，再检查是否有用户信息
    if (token) {
      const userInfo = this.getUserInfo()
      console.log('用户信息:', userInfo)
      return !!userInfo
    }
    
    return false
  }

  // 获取当前用户
  getCurrentUser() {
    return this.getUserInfo()
  }
}

// 创建全局实例
const httpRequest = new HttpRequest()

// 添加默认的响应拦截器来处理常见的错误
httpRequest.addResponseInterceptor((response) => {
  if (response.status === 401) {
    // 未授权，清除用户信息
    httpRequest.clearToken()
    httpRequest.clearUserInfo()
    // 不再直接跳转到登录页，让路由守卫来处理跳转逻辑
    // window.location.href = '/login'
  }
  return response
})

// 导出实例和类
export default httpRequest
export { HttpRequest }