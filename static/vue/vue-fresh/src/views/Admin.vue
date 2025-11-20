<template>
  <div class="admin-container">
    <h1 class="page-title">管理员面板</h1>
    
    <div class="admin-content">
      <!-- 管理导航 -->
      <div class="admin-nav">
        <button 
          v-for="tab in adminTabs" 
          :key="tab.id"
          :class="{ active: activeTab === tab.id }"
          @click="switchTab(tab.id)"
          class="nav-button"
        >
          {{ tab.name }}
        </button>
      </div>
      
      <!-- 用户管理 -->
      <div v-if="activeTab === 'users'" class="admin-tab-content">
        <h2>用户管理</h2>
        <div class="admin-actions">
          <button @click="showAddUserModal" class="btn-add">添加用户</button>
        </div>
        <div class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>用户名</th>
                <th>角色</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in paginatedUsers" :key="user.userId">
                <td>{{ user.userId }}</td>
                <td>{{ user.username }}</td>
                <td>{{ user.role }}</td>
                <td>
                  <!-- <button @click="editUser(user)" class="btn-edit">编辑</button> -->
                  <button @click="deleteUser(user.userId)" class="btn-delete">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <!-- 用户分页控件 -->
        <div class="pagination-controls" v-if="users.length > pagination.users.pageSize">
          <button 
            @click="changeUserPage(1)" 
            :disabled="pagination.users.currentPage === 1"
            class="pagination-btn"
          >
            首页
          </button>
          <button 
            @click="changeUserPage(pagination.users.currentPage - 1)" 
            :disabled="pagination.users.currentPage === 1"
            class="pagination-btn"
          >
            上一页
          </button>
          <span class="pagination-info">
            第 {{ pagination.users.currentPage }} 页，共 {{ Math.ceil(users.length / pagination.users.pageSize) }} 页
          </span>
          <button 
            @click="changeUserPage(pagination.users.currentPage + 1)" 
            :disabled="pagination.users.currentPage === Math.ceil(users.length / pagination.users.pageSize)"
            class="pagination-btn"
          >
            下一页
          </button>
          <button 
            @click="changeUserPage(Math.ceil(users.length / pagination.users.pageSize))" 
            :disabled="pagination.users.currentPage === Math.ceil(users.length / pagination.users.pageSize)"
            class="pagination-btn"
          >
            末页
          </button>
          <span class="pagination-info">
            共 {{ users.length }} 条记录
          </span>
        </div>
      </div>
      
      <!-- 商品管理 -->
      <div v-if="activeTab === 'products'" class="admin-tab-content">
        <h2>商品管理</h2>
        <div class="admin-actions">
          <button @click="showAddProductModal" class="btn-add">添加商品</button>
        </div>
        <div class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>商品名称</th>
                <th>价格</th>
                <th>库存</th>
                <th>状态</th>
                <th>图片</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="product in paginatedProducts" :key="product.productId">
                <td>{{ product.productId }}</td>
                <td>{{ product.productName }}</td>
                <td>¥{{ product.price }}</td>
                <td>{{ product.stock }}</td>
                <td>{{ product.status === 1 ? '上架' : '下架' }}</td>
                <td>
                  <img 
                    v-if="product.imageUrl" 
                    :src="getImagePath(product.imageUrl)" 
                    :alt="product.productName" 
                    class="product-image-preview"
                  />
                  <span v-else>无图片</span>
                </td>
                <td>
                  <button @click="editProduct(product)" class="btn-edit">编辑</button>
                  <button @click="deleteProduct(product.productId)" class="btn-delete">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <!-- 商品分页控件 -->
        <div class="pagination-controls" v-if="products.length > pagination.products.pageSize">
          <button 
            @click="changeProductPage(1)" 
            :disabled="pagination.products.currentPage === 1"
            class="pagination-btn"
          >
            首页
          </button>
          <button 
            @click="changeProductPage(pagination.products.currentPage - 1)" 
            :disabled="pagination.products.currentPage === 1"
            class="pagination-btn"
          >
            上一页
          </button>
          <span class="pagination-info">
            第 {{ pagination.products.currentPage }} 页，共 {{ Math.ceil(products.length / pagination.products.pageSize) }} 页
          </span>
          <button 
            @click="changeProductPage(pagination.products.currentPage + 1)" 
            :disabled="pagination.products.currentPage === Math.ceil(products.length / pagination.products.pageSize)"
            class="pagination-btn"
          >
            下一页
          </button>
          <button 
            @click="changeProductPage(Math.ceil(products.length / pagination.products.pageSize))" 
            :disabled="pagination.products.currentPage === Math.ceil(products.length / pagination.products.pageSize)"
            class="pagination-btn"
          >
            末页
          </button>
          <span class="pagination-info">
            共 {{ products.length }} 条记录
          </span>
        </div>
      </div>
      
      <!-- 订单管理 -->
      <div v-if="activeTab === 'orders'" class="admin-tab-content">
        <h2>订单管理</h2>
        <div class="data-table">
          <table>
            <thead>
              <tr>
                <th>订单ID</th>
                <th>用户ID</th>
                <th>总金额</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="order in paginatedOrders" :key="order.orderId">
                <td>{{ order.orderId }}</td>
                <td>{{ order.userId }}</td>
                <td>¥{{ order.totalAmount }}</td>
                <td>{{ order.status }}</td>
                <td>
                  <button @click="viewOrder(order.orderId)" class="btn-view">查看</button>
                  <button @click="editOrder(order)" class="btn-edit">编辑</button>
                  <button @click="deleteOrder(order.orderId)" class="btn-delete">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <!-- 订单分页控件 -->
        <div class="pagination-controls" v-if="orders.length > pagination.orders.pageSize">
          <button 
            @click="changeOrderPage(1)" 
            :disabled="pagination.orders.currentPage === 1"
            class="pagination-btn"
          >
            首页
          </button>
          <button 
            @click="changeOrderPage(pagination.orders.currentPage - 1)" 
            :disabled="pagination.orders.currentPage === 1"
            class="pagination-btn"
          >
            上一页
          </button>
          <span class="pagination-info">
            第 {{ pagination.orders.currentPage }} 页，共 {{ Math.ceil(orders.length / pagination.orders.pageSize) }} 页
          </span>
          <button 
            @click="changeOrderPage(pagination.orders.currentPage + 1)" 
            :disabled="pagination.orders.currentPage === Math.ceil(orders.length / pagination.orders.pageSize)"
            class="pagination-btn"
          >
            下一页
          </button>
          <button 
            @click="changeOrderPage(Math.ceil(orders.length / pagination.orders.pageSize))" 
            :disabled="pagination.orders.currentPage === Math.ceil(orders.length / pagination.orders.pageSize)"
            class="pagination-btn"
          >
            末页
          </button>
          <span class="pagination-info">
            共 {{ orders.length }} 条记录
          </span>
        </div>
      </div>
    </div>
    
    <!-- 添加/编辑用户模态框 -->
    <div v-if="showUserModal" class="modal-overlay" @click="closeUserModal">
      <div class="modal-content" @click.stop>
        <h3>{{ isEditUser ? '编辑用户' : '添加用户' }}</h3>
        <form @submit.prevent="saveUser">
          <div class="form-group">
            <label>用户名：</label>
            <input type="text" v-model="currentUser.username" required />
          </div>
          <!-- <div class="form-group">
            <label>邮箱：</label>
            <input type="email" v-model="currentUser.email" required />
          </div> -->
          <div class="form-group">
            <label>密码：</label>
            <input type="password" v-model="currentUser.password" :required="!isEditUser" />
          </div>
          <div class="form-group">
            <label>角色：</label>
            <select v-model="currentUser.role">
              <option value="user">普通用户</option>
              <option value="admin">管理员</option>
            </select>
          </div>
          <div class="form-actions">
            <button type="button" @click="closeUserModal" class="btn-cancel">取消</button>
            <button type="submit" class="btn-save">保存</button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 添加/编辑商品模态框 -->
    <div v-if="showProductModal" class="modal-overlay" @click="closeProductModal">
      <div class="modal-content" @click.stop>
        <h3>{{ isEditProduct ? '编辑商品' : '添加商品' }}</h3>
        <form @submit.prevent="saveProduct">
          <div class="form-group">
                <label>商品名称：</label>
                <input type="text" v-model="currentProduct.productName" required />
              </div>
              <div class="form-group">
                <label>价格：</label>
                <input type="number" step="0.01" v-model="currentProduct.price" required />
              </div>
              <div class="form-group">
                <label>库存：</label>
                <input type="number" v-model="currentProduct.stock" required />
              </div>
              <div class="form-group">
                <label>状态：</label>
                <select v-model="currentProduct.status">
                  <option :value="1">上架</option>
                  <option :value="0">下架</option>
                </select>
              </div>
              <div class="form-group">
                <label>商品图片：</label>
                <input type="file" @change="handleImageUpload" accept="image/*" />
                <div v-if="currentProduct.imageUrl" class="image-preview">
                  <img :src="getImagePath(currentProduct.imageUrl)" :alt="currentProduct.productName" />
                </div>
              </div>
          <div class="form-actions">
            <button type="button" @click="closeProductModal" class="btn-cancel">取消</button>
            <button type="submit" class="btn-save">保存</button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 编辑订单模态框 -->
    <div v-if="showEditOrderModal" class="modal-overlay" @click="closeOrderModal">
      <div class="modal-content" @click.stop>
        <h3>编辑订单</h3>
        <form @submit.prevent="saveOrder">
          <div class="form-group">
            <label>订单ID：</label>
            <input type="text" v-model="currentOrder.id" disabled />
          </div>
          <div class="form-group">
            <label>用户ID：</label>
            <input type="text" v-model="currentOrder.userId" disabled />
          </div>
          <div class="form-group">
            <label>总金额：</label>
            <input type="number" step="0.01" v-model="currentOrder.totalPrice" disabled />
          </div>
          <div class="form-group">
            <label>状态：</label>
            <select v-model="currentOrder.status">
              <option value="待支付">待支付</option>
              <option value="已支付">已支付</option>
              <option value="已发货">已发货</option>
              <option value="已完成">已完成</option>
              <option value="已取消">已取消</option>
            </select>
          </div>
          <div class="form-actions">
            <button type="button" @click="closeOrderModal" class="btn-cancel">取消</button>
            <button type="submit" class="btn-save">保存</button>
          </div>
        </form>
      </div>
    </div>
    
    <!-- 订单详情模态框 -->
    <div v-if="showOrderDetailModal" class="modal-overlay" @click="showOrderDetailModal = false">
      <div class="modal-content" @click.stop>
        <h3>订单详情</h3>
        <div class="order-detail-content">
          <div class="form-group">
            <label>订单ID：</label>
            <span>{{ orderDetail.orderId }}</span>
          </div>
          <div class="form-group">
            <label>用户ID：</label>
            <span>{{ orderDetail.userId }}</span>
          </div>
          <div class="form-group">
            <label>总金额：</label>
            <span>{{ orderDetail.totalAmount }}</span>
          </div>
          <div class="form-group">
            <label>订单项：</label>
            <div class="order-items">
              <div v-for="(item, index) in orderDetail.orderItemVoList" :key="index" class="order-item">
                <div class="item-row">
                  <span class="item-label">商品名称:</span>
                  <span>{{ item.productName }}</span>
                </div>
                <div class="item-row">
                  <span class="item-label">单价:</span>
                  <span>{{ item.price }}</span>
                </div>
                <div class="item-row">
                  <span class="item-label">数量:</span>
                  <span>{{ item.quantity }}</span>
                </div>
                <div class="item-row">
                  <span class="item-label">小计:</span>
                  <span>{{ item.totalPrice }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="form-actions">
          <button type="button" @click="showOrderDetailModal = false" class="btn-cancel">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { userAdminApi, productAdminApi, orderAdminApi } from '@/api/admin';
import { orderApi } from '@/api/index';
import { getImagePath } from '@/utils/imageHelper';

export default {
  name: 'Admin',
  data() {
    return {
      activeTab: 'users',
      adminTabs: [
        { id: 'users', name: '用户管理' },
        { id: 'products', name: '商品管理' },
        { id: 'orders', name: '订单管理' }
      ],
      // 用户数据
      users: [],
      // 商品数据
      products: [],
      // 订单数据
      orders: [],
      // 分页配置
      pagination: {
        users: {
          currentPage: 1,
          pageSize: 10,
          total: 0
        },
        products: {
          currentPage: 1,
          pageSize: 10,
          total: 0
        },
        orders: {
          currentPage: 1,
          pageSize: 10,
          total: 0
        }
      },
      // 用户模态框
      showUserModal: false,
      isEditUser: false,
      currentUser: {
        id: '',
        username: '',
        email: '',
        password: '',
        role: 0
      },
      // 商品模态框
      showProductModal: false,
      isEditProduct: false,
      currentProduct: {
        productId: '',
        productName: '',
        price: 0,
        stock: 0,
        imageUrl: '',
        status: 1
      },
      newImageFile: null,
      newImagePreview: '',
      existingImagePreview: '',
      // 订单模态框
      showOrderModal: false,
      showOrderDetailModal: false,
      showEditOrderModal: false,
      isEditOrder: false,
      currentOrder: {
        id: '',
        userId: '',
        productId: '',
        quantity: 0,
        totalPrice: 0,
        status: ''
      },
      // 订单详情
      orderDetail: {
        orderId: '',
        userId: '',
        totalAmount: 0,
        orderItemVoList: []
      }
    };
  },
  async mounted() {
    // 页面加载时获取所有数据
    await this.loadAllData();
  },
  computed: {
    // 计算用户分页数据
    paginatedUsers() {
      const { currentPage, pageSize } = this.pagination.users;
      const startIndex = (currentPage - 1) * pageSize;
      const endIndex = startIndex + pageSize;
      return this.users.slice(startIndex, endIndex);
    },
    
    // 计算商品分页数据
    paginatedProducts() {
      const { currentPage, pageSize } = this.pagination.products;
      const startIndex = (currentPage - 1) * pageSize;
      const endIndex = startIndex + pageSize;
      return this.products.slice(startIndex, endIndex);
    },
    
    // 计算订单分页数据
    paginatedOrders() {
      const { currentPage, pageSize } = this.pagination.orders;
      const startIndex = (currentPage - 1) * pageSize;
      const endIndex = startIndex + pageSize;
      return this.orders.slice(startIndex, endIndex);
    }
  },
  methods: {
    async loadAllData() {
      await this.loadUsers();
      await this.loadProducts();
      await this.loadOrders();
    },
    
    // 用户分页控制方法
    changeUserPage(page) {
      const totalPages = Math.ceil(this.users.length / this.pagination.users.pageSize);
      if (page >= 1 && page <= totalPages) {
        this.pagination.users.currentPage = page;
      }
    },
    
    // 商品分页控制方法
    changeProductPage(page) {
      const totalPages = Math.ceil(this.products.length / this.pagination.products.pageSize);
      if (page >= 1 && page <= totalPages) {
        this.pagination.products.currentPage = page;
      }
    },
    
    // 订单分页控制方法
    changeOrderPage(page) {
      const totalPages = Math.ceil(this.orders.length / this.pagination.orders.pageSize);
      if (page >= 1 && page <= totalPages) {
        this.pagination.orders.currentPage = page;
      }
    },
    
    // 当数据加载完成后重置分页
    resetPagination() {
      this.pagination.users.currentPage = 1;
      this.pagination.products.currentPage = 1;
      this.pagination.orders.currentPage = 1;
    },

    // 加载用户数据
    async loadUsers() {
      try {
        const response = await userAdminApi.getUsers();
        // 根据新的API响应格式处理用户数据
        // API响应结构: { code: 200, msg: "ok", data: [...], dataCount: null }
        const users = response.data.data || [];
        this.users = users.map(user => ({
          ...user,
          userId: user.userId,
          username: user.username,
          // 注意：API响应中没有email字段，所以这里不处理email
          role: user.role === 'admin' ? '管理员' : '普通用户'
        }));
        // 更新分页总数并重置当前页
        this.pagination.users.total = this.users.length;
        this.pagination.users.currentPage = 1;
      } catch (error) {
        console.error('加载用户数据失败:', error);
        this.$message.error('加载用户数据失败');
      }
    },

    // 加载商品数据
    async loadProducts() {
      try {
        const response = await productAdminApi.getProducts();
        // 根据新的API响应格式处理商品数据
        // API响应结构: { code: 200, msg: "ok", data: [...], dataCount: null }
        const products = response.data.data || [];
        this.products = products.map(product => ({
          ...product,
          productId: product.productId,
          productName: product.productName,
          price: product.price,
          stock: product.stock,
          status: product.status,
          image: product.imageUrl
        }));
        // 更新分页总数并重置当前页
        this.pagination.products.total = this.products.length;
        this.pagination.products.currentPage = 1;
      } catch (error) {
        console.error('加载商品数据失败:', error);
        this.$message.error('加载商品数据失败');
      }
    },

    // 加载订单数据
    async loadOrders() {
      try {
        const response = await orderAdminApi.getOrders();
        // 根据新的API响应格式处理订单数据
        // API响应结构: { code: 200, msg: "ok", data: [...], dataCount: null }
        const orders = response.data.data || [];
        this.orders = orders.map(order => ({
          ...order,
          orderId: order.orderId,
          userId: order.userId,
          totalPrice: order.totalAmount,
          status: order.status
        }));
        // 更新分页总数并重置当前页
        this.pagination.orders.total = this.orders.length;
        this.pagination.orders.currentPage = 1;
      } catch (error) {
        console.error('加载订单数据失败:', error);
        this.$message.error('加载订单数据失败');
      }
    },
    switchTab(tabId) {
      this.activeTab = tabId;
    },
    // 用户管理方法
    showAddUserModal() {
      this.currentUser = {
        username: '',
        email: '',
        password: '',
        role: 0
      };
      this.isEditUser = false;
      this.showUserModal = true;
    },

    // 编辑用户
    editUser(user) {
      this.currentUser = { ...user };
      this.isEditUser = true;
      this.showUserModal = true;
    },

    // 保存用户
    async saveUser() {
      try {
        let response;
        if (this.isEditUser) {
          response = await userAdminApi.updateUser(this.currentUser);
          this.$message.success('用户更新成功');
        } else {
          response = await userAdminApi.addUser(this.currentUser);
          this.$message.success('用户添加成功');
        }
        this.showUserModal = false;
        await this.loadUsers();
      } catch (error) {
        console.error('保存用户失败:', error);
        this.$message.error('保存用户失败: ' + error.message);
      }
    },

    // 删除用户
    async deleteUser(userId) {
      try {
        await this.$confirm('确定要删除这个用户吗？', '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        });
        
        const response = await userAdminApi.deleteUser(userId);
        this.$message.success('用户删除成功');
        await this.loadUsers();
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除用户失败:', error);
          this.$message.error('删除用户失败: ' + error.message);
        }
      }
    },
    closeUserModal() {
      this.showUserModal = false;
      this.editingUser = null;
    },
    // 商品管理方法
    showAddProductModal() {
      this.currentProduct = {
        productId: '',
        productName: '',
        price: 0,
        stock: 0,
        imageUrl: '',
        status: 1
      };
      this.isEditProduct = false;
      this.showProductModal = true;
      this.newImageFile = null;
      this.existingImagePreview = '';
    },

    // 编辑商品
    editProduct(product) {
      this.currentProduct = {
        productId: product.productId,
        productName: product.productName,
        price: product.price,
        stock: product.stock,
        imageUrl: product.image,
        status: product.status
      };
      this.isEditProduct = true;
      this.showProductModal = true;
      this.newImageFile = null;
      this.existingImagePreview = product.image ? getImagePath(product.image) : '';
    },

    // 处理图片选择
    handleImageUpload(event) {
      const file = event.target.files[0];
      if (file) {
        // 检查文件类型
        const validTypes = ['image/jpeg', 'image/png', 'image/gif'];
        if (!validTypes.includes(file.type)) {
          this.$message.error('请选择有效的图片文件 (JPEG, PNG, GIF)');
          return;
        }
        
        // 检查文件大小 (最大5MB)
        if (file.size > 5 * 1024 * 1024) {
          this.$message.error('图片文件大小不能超过5MB');
          return;
        }
        
        this.newImageFile = file;
        
        // 预览新图片
        const reader = new FileReader();
        reader.onload = (e) => {
          this.newImagePreview = e.target.result;
        };
        reader.readAsDataURL(file);
      }
    },

    // 上传图片
    async uploadImage() {
      if (!this.newImageFile) return '';
      
      try {
        const formData = new FormData();
        formData.append('file', this.newImageFile);
        
        const response = await productAdminApi.uploadImage(formData);
        return response.data.data; // 返回图片路径
      } catch (error) {
        console.error('图片上传失败:', error);
        this.$message.error('图片上传失败: ' + error.message);
        return '';
      }
    },

    // 保存商品
    async saveProduct() {
      try {
        // 如果有新图片，先上传图片
        if (this.newImageFile) {
          const imagePath = await this.uploadImage();
          if (imagePath) {
            this.currentProduct.imageUrl = imagePath;
          } else {
            this.$message.error('图片上传失败，无法保存商品');
            return;
          }
        }
        
        let response;
        if (this.isEditProduct) {
          response = await productAdminApi.updateProduct(this.currentProduct);
          this.$message.success('商品更新成功');
        } else {
          response = await productAdminApi.addProduct(this.currentProduct);
          this.$message.success('商品添加成功');
        }
        
        this.showProductModal = false;
        await this.loadProducts();
      } catch (error) {
        console.error('保存商品失败:', error);
        this.$message.error('保存商品失败: ' + error.message);
      }
    },

    // 删除商品
    async deleteProduct(productId) {
      try {
        await this.$confirm('确定要删除这个商品吗？', '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        });
        
        const response = await productAdminApi.deleteProduct(productId);
        this.$message.success('商品删除成功');
        await this.loadProducts();
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除商品失败:', error);
          this.$message.error('删除商品失败: ' + error.message);
        }
      }
    },
    closeProductModal() {
      this.showProductModal = false;
      this.editingProduct = null;
      // 清空文件输入框
      const imageInput = document.querySelector('input[type="file"]');
      if (imageInput) {
        imageInput.value = '';
      }
    },
    // 订单管理方法
    // 查看订单详情
    async viewOrder(orderId) {
      try {
        // 从后端获取订单详情
        const response = await orderApi.getOrderDetail(orderId);
        if (response.code === 200) {
          this.orderDetail = response.data;
          this.showOrderDetailModal = true;
        } else {
          this.$message.error('获取订单详情失败: ' + response.message);
        }
      } catch (error) {
        console.error('获取订单详情失败:', error);
        this.$message.error('获取订单详情失败: ' + error.message);
      }
    },

    // 编辑订单
    editOrder(order) {
      this.currentOrder = { ...order };
      this.showEditOrderModal = true;
    },

    // 保存订单更改
    async saveOrder() {
      try {
        const response = await orderAdminApi.updateOrder(this.currentOrder);
        this.$message.success('订单更新成功');
        this.showEditOrderModal = false;
        await this.loadOrders();
      } catch (error) {
        console.error('保存订单失败:', error);
        this.$message.error('保存订单失败: ' + error.message);
      }
    },

    // 删除订单
    async deleteOrder(orderId) {
      try {
        await this.$confirm('确定要删除这个订单吗？', '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        });
        
        const response = await orderAdminApi.deleteOrder(orderId);
        this.$message.success('订单删除成功');
        await this.loadOrders();
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除订单失败:', error);
          this.$message.error('删除订单失败: ' + error.message);
        }
      }
    },
    closeOrderModal() {
      this.showOrderModal = false;
      this.editingOrder = null;
    },
    getImagePath
  }
};
</script>

<style scoped>
.admin-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

.admin-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.admin-nav {
  display: flex;
  border-bottom: 1px solid #eee;
}

.nav-button {
  flex: 1;
  padding: 15px 20px;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 16px;
  color: #666;
  transition: all 0.3s ease;
}

.nav-button:hover {
  background: #f5f5f5;
}

.nav-button.active {
  color: #42b983;
  border-bottom: 3px solid #42b983;
  background: #f9f9f9;
}

.admin-tab-content {
  padding: 20px;
}

.admin-actions {
  margin-bottom: 20px;
  text-align: right;
}

.btn-add {
  background: #42b983;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.btn-add:hover {
  background: #359c6d;
}

.data-table {
  overflow-x: auto;
}

.data-table table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background: #f8f9fa;
  font-weight: 600;
  color: #333;
}

.data-table tbody tr:hover {
  background: #f5f5f5;
}

.product-image-preview {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
}

.btn-edit,
.btn-delete,
.btn-view {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 5px;
}

.btn-edit {
  background: #ffc107;
  color: #212529;
}

.btn-edit:hover {
  background: #e0a800;
}

.btn-delete {
  background: #dc3545;
  color: white;
}

.btn-delete:hover {
  background: #c82333;
}

.btn-view {
  background: #17a2b8;
  color: white;
}

.btn-view:hover {
  background: #138496;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-content h3 {
  margin-top: 0;
  padding: 20px 20px 10px;
  border-bottom: 1px solid #eee;
}

.form-group {
  padding: 10px 20px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

.image-preview {
  margin-top: 10px;
}

.image-preview img {
  max-width: 100%;
  max-height: 200px;
  border-radius: 4px;
}

.form-actions {
  padding: 20px;
  text-align: right;
  border-top: 1px solid #eee;
}

.btn-cancel,
.btn-save {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  margin-left: 10px;
}

.btn-cancel {
  background: #6c757d;
  color: white;
}

.btn-cancel:hover {
  background: #5a6268;
}

.btn-save {
  background: #42b983;
  color: white;
}

.btn-save:hover {
  background: #359c6d;
}

/* 订单详情模态框样式 */
.order-detail-content {
  padding: 20px;
}

.order-detail-content .form-group {
  margin-bottom: 15px;
}

.order-detail-content label {
  display: inline-block;
  width: 80px;
  font-weight: bold;
}

.order-detail-content span {
  margin-left: 10px;
}

.order-items {
  margin-top: 10px;
  border: 1px solid #eee;
  border-radius: 4px;
  padding: 10px;
}

.order-item {
  padding: 10px;
  border-bottom: 1px solid #eee;
}

.order-item:last-child {
  border-bottom: none;
}

.item-row {
  margin-bottom: 5px;
}

.item-label {
  font-weight: bold;
  margin-right: 10px;
}
</style>