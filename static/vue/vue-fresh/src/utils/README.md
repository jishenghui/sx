# 全局请求类使用说明

## 概述

全局请求类 `HttpRequest` 提供了一个统一的接口来处理HTTP请求和会话管理。它支持以下功能：

1. 统一的HTTP请求方法（GET, POST, PUT, DELETE）
2. Token管理（localStorage/sessionStorage）
3. 用户信息管理
4. 请求和响应拦截器
5. 错误处理

## 安装和使用

### 1. 导入全局请求实例

```javascript
import httpRequest from '@/utils/request'
```

### 2. 基本HTTP请求

```javascript
// GET请求
const getData = async () => {
  try {
    const response = await httpRequest.get('/api/data')
    console.log(response.data)
  } catch (error) {
    console.error(error)
  }
}

// POST请求
const postData = async (data) => {
  try {
    const response = await httpRequest.post('/api/data', data)
    console.log(response.data)
  } catch (error) {
    console.error(error)
  }
}

// PUT请求
const putData = async (id, data) => {
  try {
    const response = await httpRequest.put(`/api/data/${id}`, data)
    console.log(response.data)
  } catch (error) {
    console.error(error)
  }
}

// DELETE请求
const deleteData = async (id) => {
  try {
    const response = await httpRequest.delete(`/api/data/${id}`)
    console.log(response.data)
  } catch (error) {
    console.error(error)
  }
}
```

### 3. 会话管理

```javascript
// 登录
const login = async (username, password) => {
  try {
    const response = await httpRequest.post('/api/login', { username, password })
    if (response.data.success) {
      // 保存token和用户信息
      httpRequest.setToken(response.data.data.token, true) // true表示记住登录
      httpRequest.setUserInfo(response.data.data, true)
    }
    return response.data
  } catch (error) {
    console.error(error)
  }
}

// 检查登录状态
const checkLogin = () => {
  return httpRequest.isLoggedIn()
}

// 获取当前用户
const getCurrentUser = () => {
  return httpRequest.getCurrentUser()
}

// 登出
const logout = async () => {
  try {
    await httpRequest.post('/api/logout')
  } catch (error) {
    console.warn('Logout API call failed:', error)
  } finally {
    // 清除本地token和用户信息
    httpRequest.clearToken()
    httpRequest.clearUserInfo()
  }
}
```

### 4. 拦截器

```javascript
// 添加请求拦截器
httpRequest.addRequestInterceptor((config) => {
  // 在发送请求之前做些什么
  console.log('Request:', config)
  return config
})

// 添加响应拦截器
httpRequest.addResponseInterceptor((response) => {
  // 对响应数据做点什么
  console.log('Response:', response)
  return response
})
```

## API参考

### HttpRequest类方法

#### 构造函数
```javascript
new HttpRequest(baseURL = '')
```

#### HTTP方法
- `get(url, params, options)` - GET请求
- `post(url, data, options)` - POST请求
- `put(url, data, options)` - PUT请求
- `delete(url, options)` - DELETE请求
- `request(url, options)` - 通用请求方法

#### 会话管理方法
- `setToken(token, remember)` - 设置token
- `getToken()` - 获取token
- `clearToken()` - 清除token
- `setUserInfo(userInfo, remember)` - 设置用户信息
- `getUserInfo()` - 获取用户信息
- `clearUserInfo()` - 清除用户信息
- `isLoggedIn()` - 检查是否已登录
- `getCurrentUser()` - 获取当前用户
- `login(username, password, remember)` - 登录
- `logout()` - 登出

#### 拦截器方法
- `addRequestInterceptor(interceptor)` - 添加请求拦截器
- `addResponseInterceptor(interceptor)` - 添加响应拦截器

## 示例

请参考 `api-example.js` 文件获取更多使用示例。