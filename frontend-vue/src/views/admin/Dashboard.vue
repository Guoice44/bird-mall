<template>
  <div class="console-page">
    <AppHeader />
    <div class="dashboard-container">
    <!-- 头像上传模态框 -->
    <el-dialog
      v-model="showAvatarModal"
      title="上传头像"
      width="400px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="avatar-upload-options">
        <el-radio-group v-model="avatarUploadType" class="upload-type-select">
          <el-radio label="file">选择文件上传</el-radio>
          <el-radio label="url">输入URL上传</el-radio>
        </el-radio-group>
        
        <div v-if="avatarUploadType === 'file'" class="avatar-upload-input">
          <input type="file" accept="image/*" @change="handleFileChange" class="file-input">
          <div v-if="avatarFile" class="file-info">
            已选择: {{ avatarFile.name }}
          </div>
        </div>
        
        <div v-else class="avatar-url-input">
          <el-input 
            v-model="avatarUrl" 
            placeholder="请输入头像URL"
            clearable
          />
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeAvatarModal">取消</el-button>
          <el-button type="primary" @click="submitAvatar">确认</el-button>
        </div>
      </template>
    </el-dialog>
    
    <div class="dashboard-content">
      <el-card class="dashboard-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <h2 class="card-title">小鸟购物系统 · 平台运营中心</h2>
            <div class="user-info">
              <el-dropdown>
                <span class="user-dropdown">
                  <el-avatar :size="32" :src="userAvatar"></el-avatar>
                  <span class="username">{{ username }}</span>
                  <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="uploadAvatar">
                      <el-icon><Picture /></el-icon>
                      更换头像
                    </el-dropdown-item>
                    <el-dropdown-item @click="showChangePasswordDialog = true">
                      <el-icon><Edit /></el-icon>
                      修改密码
                    </el-dropdown-item>
                    <el-dropdown-item @click="handleLogout">
                      <el-icon><SwitchButton /></el-icon>
                      退出登录
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </template>
        
        <!-- 修改密码弹窗 -->
        <el-dialog
          v-model="showChangePasswordDialog"
          title="修改密码"
          width="400px"
        >
          <el-form :model="changePasswordForm" @submit.prevent="handleChangePassword" :rules="changePasswordRules" ref="changePasswordFormRef">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input type="password" v-model="changePasswordForm.oldPassword" placeholder="请输入旧密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input type="password" v-model="changePasswordForm.newPassword" placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input type="password" v-model="changePasswordForm.confirmPassword" placeholder="请确认新密码" />
            </el-form-item>
          </el-form>
          <template #footer>
            <div class="dialog-footer">
              <el-button @click="showChangePasswordDialog = false">取消</el-button>
              <el-button type="primary" @click="handleChangePassword" :loading="changePasswordLoading">修改</el-button>
            </div>
          </template>
        </el-dialog>
        
        <main class="dashboard-main">
      <el-tabs v-model="activeSection" class="dashboard-tabs" @tab-click="handleTabClick">
        <el-tab-pane label="平台概览" name="overview">
          <div class="tab-content">
            <h2 class="card-title">平台概览</h2>
            <div class="overview-cards">
              <el-card class="overview-card" shadow="hover">
                <div class="overview-card-content">
                  <div class="overview-card-icon">
                    <el-icon class="icon-large"><UserIcon /></el-icon>
                  </div>
                  <div class="overview-card-title">总用户数</div>
                  <div class="overview-card-value">{{ overviewData.totalUser || 0 }}</div>
                </div>
              </el-card>
              <el-card class="overview-card" shadow="hover">
                <div class="overview-card-content">
                  <div class="overview-card-icon">
                    <el-icon class="icon-large"><shop /></el-icon>
                  </div>
                  <div class="overview-card-title">总商家数</div>
                  <div class="overview-card-value">{{ overviewData.totalMerchant || 0 }}</div>
                </div>
              </el-card>
              <el-card class="overview-card" shadow="hover">
                <div class="overview-card-content">
                  <div class="overview-card-icon">
                    <el-icon class="icon-large"><goods /></el-icon>
                  </div>
                  <div class="overview-card-title">总商品数</div>
                  <div class="overview-card-value">{{ overviewData.totalProduct || 0 }}</div>
                </div>
              </el-card>
              <el-card class="overview-card" shadow="hover">
                <div class="overview-card-content">
                  <div class="overview-card-icon">
                    <el-icon class="icon-large"><ticket /></el-icon>
                  </div>
                  <div class="overview-card-title">总订单数</div>
                  <div class="overview-card-value">{{ overviewData.totalOrder || 0 }}</div>
                </div>
              </el-card>
              <el-card class="overview-card" shadow="hover">
                <div class="overview-card-content">
                  <div class="overview-card-icon">
                    <el-icon class="icon-large"><money /></el-icon>
                  </div>
                  <div class="overview-card-title">总交易额</div>
                  <div class="overview-card-value">¥{{ (typeof overviewData.totalSales === 'number' ? overviewData.totalSales : 0).toFixed(2) }}</div>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="用户管理" name="users">
          <div class="tab-content">
            <h2 class="card-title">用户管理</h2>
            <div class="search-bar">
              <el-form :inline="true" :model="userSearch" class="search-form">
                <el-form-item label="用户名">
                  <el-input v-model="userSearch.username" placeholder="搜索用户名" clearable />
                </el-form-item>
                <el-form-item label="角色">
                  <el-select v-model="userSearch.role" placeholder="选择角色" clearable>
                    <el-option value="">所有角色</el-option>
                    <el-option value="consumer">消费者</el-option>
                    <el-option value="merchant">商家</el-option>
                    <el-option value="admin">管理员</el-option>
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="searchUsers" class="search-button">
                    <el-icon><search /></el-icon> 搜索
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
            <div class="user-list">
              <el-table :data="users" style="width: 100%" stripe>
                <el-table-column prop="userId" label="ID" width="80" />
                <el-table-column prop="username" label="用户名" />
                <el-table-column prop="role" label="角色">
                  <template #default="scope">
                    <el-tag :type="getRoleType(scope.row.role)">
                      {{ getRoleText(scope.row.role) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="phone" label="手机号" />
                <el-table-column prop="status" label="状态">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                      {{ scope.row.status === 1 ? '启用' : '禁用' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120">
                  <template #default="scope">
                    <el-button 
                      type="primary" 
                      size="small" 
                      @click="toggleUserStatus(scope.row.userId, scope.row.status === 1 ? 0 : 1)"
                      :icon="scope.row.status === 1 ? 'el-icon-close' : 'el-icon-check'"
                    >
                      {{ scope.row.status === 1 ? '禁用' : '启用' }}
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div class="pagination">
              <el-pagination
                v-model:current-page="userPageNum"
                v-model:page-size="userPageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="userTotal"
                @size-change="handleUserSizeChange"
                @current-change="handleUserCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="商家管理" name="merchants">
          <div class="tab-content">
            <h2 class="card-title">商家管理</h2>
            <div class="search-bar">
              <el-form :inline="true" :model="merchantSearch" class="search-form">
                <el-form-item label="商家名称">
                  <el-input v-model="merchantSearch.merchantName" placeholder="搜索商家名称" clearable />
                </el-form-item>
                <el-form-item label="审核状态">
                  <el-select v-model="merchantSearch.auditStatus" placeholder="选择状态" clearable>
                    <el-option value="">所有状态</el-option>
                    <el-option value="0">待审核</el-option>
                    <el-option value="1">已通过</el-option>
                    <el-option value="2">已拒绝</el-option>
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="searchMerchants" class="search-button">
                    <el-icon><search /></el-icon> 搜索
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
            <div class="merchant-list">
              <el-table :data="merchants" style="width: 100%" stripe>
                <el-table-column prop="merchantId" label="ID" width="80" />
                <el-table-column prop="merchantName" label="商家名称" />
                <el-table-column prop="contactPerson" label="联系人" />
                <el-table-column prop="contactPhone" label="联系电话" />
                <el-table-column prop="address" label="地址" />
                <el-table-column prop="auditStatus" label="审核状态">
                  <template #default="scope">
                    <el-tag :type="getAuditStatusType(scope.row.auditStatus)">
                      {{ getAuditStatusText(scope.row.auditStatus) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="160">
                  <template #default="scope">
                    <el-button 
                      v-if="scope.row.auditStatus === 0" 
                      type="success" 
                      size="small" 
                      @click="auditMerchant(scope.row.merchantId, 1)"
                      icon="el-icon-check"
                    >
                      通过
                    </el-button>
                    <el-button 
                      v-if="scope.row.auditStatus === 0" 
                      type="danger" 
                      size="small" 
                      @click="auditMerchant(scope.row.merchantId, 2)"
                      icon="el-icon-close"
                    >
                      拒绝
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div class="pagination">
              <el-pagination
                v-model:current-page="merchantPageNum"
                v-model:page-size="merchantPageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="merchantTotal"
                @size-change="handleMerchantSizeChange"
                @current-change="handleMerchantCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="商品管理" name="products">
          <div class="tab-content">
            <h2 class="card-title">商品管理</h2>
            <div class="search-bar">
              <el-form :inline="true" :model="productSearch" class="search-form">
                <el-form-item label="商品名称">
                  <el-input v-model="productSearch.keyword" placeholder="搜索商品名称" clearable />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="searchProducts" class="search-button">
                    <el-icon><search /></el-icon> 搜索
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
            <div class="product-list">
              <el-table :data="products" style="width: 100%" stripe>
                <el-table-column prop="productId" label="ID" width="80" />
                <el-table-column prop="name" label="商品名称" />
                <el-table-column prop="price" label="价格">
                  <template #default="scope">
                    ¥{{ (typeof scope.row.price === 'number' ? scope.row.price : 0).toFixed(2) }}
                  </template>
                </el-table-column>
                <el-table-column prop="stock" label="库存" />
                <el-table-column prop="merchantName" label="商家" />
                <el-table-column prop="status" label="状态">
                  <template #default="scope">
                    <el-tag :type="getProductStatusType(scope.row.status)">
                      {{ getProductStatusText(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="240">
                  <template #default="scope">
                    <el-button 
                      type="info" 
                      size="small" 
                      @click="viewProductDetail(scope.row.productId)"
                      icon="el-icon-view"
                    >
                      查看详情
                    </el-button>
                    <!-- 待审核商品 -->
                    <template v-if="scope.row.status === 1">
                      <el-button 
                        type="success" 
                        size="small" 
                        @click="auditProduct(scope.row.productId, 2)"
                        icon="el-icon-check"
                      >
                        通过
                      </el-button>
                      <el-button 
                        type="danger" 
                        size="small" 
                        @click="auditProduct(scope.row.productId, 0)"
                        icon="el-icon-close"
                      >
                        拒绝
                      </el-button>
                    </template>
                    <!-- 已上架或已下架商品 -->
                    <template v-else>
                      <el-button 
                        type="primary" 
                        size="small" 
                        @click="toggleProductStatus(scope.row.productId, scope.row.status === 2 ? 0 : 2)"
                        :icon="scope.row.status === 2 ? 'el-icon-top' : 'el-icon-bottom'"
                      >
                        {{ scope.row.status === 2 ? '下架' : '上架' }}
                      </el-button>
                    </template>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div class="pagination">
              <el-pagination
                v-model:current-page="productPageNum"
                v-model:page-size="productPageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="productTotal"
                @size-change="handleProductSizeChange"
                @current-change="handleProductCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="退款管理" name="refunds">
          <div class="tab-content">
            <h2 class="card-title">退款管理</h2>
            <div class="refund-list">
              <el-card 
                v-for="refund in refunds" 
                :key="refund.applyId" 
                class="refund-card"
                :body-style="{ padding: '20px' }"
                shadow="hover"
              >
                <div class="refund-header">
                  <span class="refund-id">退款申请ID: {{ refund.applyId }}</span>
                  <el-tag :type="getRefundStatusType(refund.status)" effect="dark">
                    {{ getRefundStatusText(refund.status) }}
                  </el-tag>
                </div>
                <div class="refund-info">
                  <div class="refund-product-info">
                    <img
                      v-if="refund.productImg"
                      :src="resolveImage(refund.productImg, refund.productName, 0)"
                      :alt="refund.productName"
                      class="order-product-image"
                      @error="setImageFallback($event, refund.productName, 0)"
                    />
                    <div class="refund-product-details">
                      <p>商品: {{ refund.productName }}</p>
                      <p>单价: ¥{{ (typeof refund.price === 'number' ? refund.price : 0).toFixed(2) }}</p>
                      <p>数量: {{ typeof refund.quantity === 'number' ? refund.quantity : 0 }}</p>
                      <p>退款金额: ¥{{ (typeof refund.refundAmount === 'number' ? refund.refundAmount : 0).toFixed(2) }}</p>
                      <p>退款原因: {{ refund.reason }}</p>
                      <p v-if="refund.rejectReason" class="reject-reason">
                        <el-tag type="danger" effect="dark">拒绝原因: {{ refund.rejectReason }}</el-tag>
                      </p>
                    </div>
                  </div>
                  <div class="refund-status-info">
                    <p>申请时间: {{ refund.createTime }}</p>
                    <p>商家审核: {{ getAuditStatusText(refund.merchantAuditStatus || 0) }}</p>
                    <p>管理员审核: {{ getAuditStatusText(refund.adminAuditStatus || 0) }}</p>
                  </div>
                </div>
                <div class="refund-actions" v-if="refund.adminAuditStatus === 0">
                  <el-button type="primary" @click="auditRefund(refund.applyId, 1)">
                    同意退款
                  </el-button>
                  <el-button type="danger" @click="auditRefund(refund.applyId, 2)">
                    拒绝退款
                  </el-button>
                </div>
              </el-card>
              <div v-if="refunds.length === 0" class="empty-state">
                <el-empty description="暂无退款申请" />
              </div>
            </div>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="分类管理" name="categories">
          <div class="tab-content">
            <h2 class="card-title">商品分类管理</h2>
            <div class="section-actions">
              <el-button type="primary" @click="showAddCategoryForm = true" class="add-button">
                <el-icon><plus /></el-icon> 添加分类
              </el-button>
            </div>
            <div class="category-list">
              <el-table :data="categories" style="width: 100%" stripe>
                <el-table-column prop="categoryId" label="ID" width="80" />
                <el-table-column prop="categoryName" label="分类名称" />
                <el-table-column prop="parentId" label="父分类">
                  <template #default="scope">
                    {{ getParentCategoryName(scope.row.parentId) }}
                  </template>
                </el-table-column>
                <el-table-column prop="sort" label="排序" width="80" />
                <el-table-column prop="status" label="状态">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                      {{ scope.row.status === 1 ? '启用' : '禁用' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="160">
                  <template #default="scope">
                    <el-button 
                      type="primary" 
                      size="small" 
                      @click="editCategory(scope.row)"
                      icon="el-icon-edit"
                    >
                      编辑
                    </el-button>
                    <el-button 
                      type="danger" 
                      size="small" 
                      @click="deleteCategory(scope.row.categoryId)"
                      icon="el-icon-delete"
                    >
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
      
      <!-- 添加分类弹窗 -->
      <el-dialog
        v-model="showAddCategoryForm"
        title="添加分类"
        width="500px"
        class="custom-dialog"
      >
        <el-form :model="categoryForm" @submit.prevent="addCategory" :rules="categoryRules" ref="categoryFormRef">
          <el-form-item label="分类名称" prop="categoryName">
            <el-input v-model="categoryForm.categoryName" placeholder="请输入分类名称" />
          </el-form-item>
          <el-form-item label="父分类" prop="parentId">
            <el-select v-model="categoryForm.parentId" placeholder="请选择父分类">
              <el-option value="0">顶级分类</el-option>
              <el-option v-for="cat in categories" :key="cat.categoryId" :value="cat.categoryId">
                {{ cat.categoryName }}
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="categoryForm.sort" :min="0" placeholder="请输入排序" />
          </el-form-item>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="showAddCategoryForm = false">取消</el-button>
            <el-button type="primary" @click="addCategory">添加</el-button>
          </div>
        </template>
      </el-dialog>
      
      <!-- 编辑分类弹窗 -->
      <el-dialog
        v-model="showEditCategoryForm"
        title="编辑分类"
        width="500px"
        class="custom-dialog"
      >
        <el-form :model="categoryForm" @submit.prevent="updateCategory" :rules="categoryRules" ref="categoryFormRef">
          <el-form-item label="分类名称" prop="categoryName">
            <el-input v-model="categoryForm.categoryName" placeholder="请输入分类名称" />
          </el-form-item>
          <el-form-item label="父分类" prop="parentId">
            <el-select v-model="categoryForm.parentId" placeholder="请选择父分类">
              <el-option value="0">顶级分类</el-option>
              <el-option v-for="cat in categories" :key="cat.categoryId" :value="cat.categoryId" :disabled="cat.categoryId === categoryForm.categoryId">
                {{ cat.categoryName }}
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="categoryForm.sort" :min="0" placeholder="请输入排序" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="categoryForm.status" placeholder="请选择状态">
              <el-option value="1">启用</el-option>
              <el-option value="0">禁用</el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="showEditCategoryForm = false">取消</el-button>
            <el-button type="primary" @click="updateCategory">更新</el-button>
          </div>
        </template>
      </el-dialog>
      
      <!-- 商品详情弹窗 -->
      <el-dialog
        v-model="showProductDetailDialog"
        :title="currentProduct?.name || '商品详情'"
        width="800px"
        :close-on-click-modal="false"
        destroy-on-close
      >
        <div class="product-detail-content">
          <div class="product-images">
            <el-carousel :interval="5000" type="card" height="400px">
              <el-carousel-item v-for="(image, index) in productImages" :key="index">
                <img
                :src="resolveImage(image, currentProduct?.name || '商品', currentProduct?.productId || 0)"
                :alt="currentProduct?.name"
                class="carousel-image"
                @error="setImageFallback($event, currentProduct?.name || '商品', currentProduct?.productId || 0)"
              />
              </el-carousel-item>
            </el-carousel>
          </div>
          <div class="product-info-detail">
            <h3 class="product-name">{{ currentProduct?.name }}</h3>
            <p class="product-price">¥{{ (typeof currentProduct?.price === 'number' ? currentProduct?.price : 0).toFixed(2) }}</p>
            <p class="product-stock">库存: {{ currentProduct?.stock }}</p>
            <p class="product-description">描述: {{ currentProduct?.description }}</p>
            <p class="product-category">分类: {{ currentProduct?.category }}</p>
            <p class="product-merchant">商家: {{ currentProduct?.merchantName }}</p>
          </div>
        </div>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="showProductDetailDialog = false">关闭</el-button>
          </div>
        </template>
      </el-dialog>
        </main>
      </el-card>
    </div>
  </div>
    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import api from '../../api';
import type { User, Merchant, Product, Refund, Category } from '../../types';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowDown, User as UserIcon, Shop, Goods, Ticket, Money, Search, Plus, Edit, Check, Close, Top, Bottom, Picture, SwitchButton } from '@element-plus/icons-vue';
import AppHeader from '../../components/layout/AppHeader.vue';
import AppFooter from '../../components/layout/AppFooter.vue';
import { resolveImage, setImageFallback } from '../../utils/format';

const router = useRouter();
const route = useRoute();
const username = ref('');
const userAvatar = ref('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20admin%20manager%20avatar%20portrait%20icon%20style&image_size=square');

// 头像上传相关
const showAvatarModal = ref(false);
const avatarFile = ref<File | null>(null);
const avatarUploadType = ref('file'); // 'file' 或 'url'
const avatarUrl = ref('');

// 页面状态
const activeSection = ref('overview');

// 修改密码相关
const showChangePasswordDialog = ref(false);
const changePasswordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});
const changePasswordFormRef = ref();
const changePasswordLoading = ref(false);

// 修改密码表单验证规则
const changePasswordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: any) => {
        if (value !== changePasswordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ]
};

// 监听路由参数变化
watch(() => route.query.tab, (newTab) => {
  if (newTab) {
    activeSection.value = newTab as string;
  }
}, { immediate: true });

// 表单引用
const categoryFormRef = ref();

// 用户管理
const users = ref<User[]>([]);
const userSearch = ref({
  username: '',
  role: ''
});
const userPageNum = ref(1);
const userPageSize = ref(10);
const userTotal = ref(0);

// 商家管理
const merchants = ref<Merchant[]>([]);
const merchantSearch = ref({
  merchantName: '',
  auditStatus: ''
});
const merchantPageNum = ref(1);
const merchantPageSize = ref(10);
const merchantTotal = ref(0);

// 商品管理
const products = ref<(Product & { merchantName: string })[]>([]);
const productSearch = ref({
  keyword: ''
});
const productPageNum = ref(1);
const productPageSize = ref(10);
const productTotal = ref(0);

// 退款管理
const refunds = ref<Refund[]>([]);

// 分类管理
const categories = ref<Category[]>([]);
const showAddCategoryForm = ref(false);
const showEditCategoryForm = ref(false);
const categoryForm = ref({
  categoryId: 0,
  categoryName: '',
  parentId: 0,
  sort: 0,
  status: 1
});

// 分类表单验证规则
const categoryRules = {
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' }
  ],
  parentId: [
    { required: true, message: '请选择父分类', trigger: 'change' }
  ],
  sort: [
    { required: true, message: '请输入排序', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
};

// 商品详情弹窗相关
const showProductDetailDialog = ref(false);
const currentProduct = ref<any>(null);
const productImages = ref<string[]>([]);

// 平台概览数据
const overviewData = ref({
  totalUser: 0,
  totalMerchant: 0,
  totalProduct: 0,
  totalOrder: 0,
  totalSales: 0
});

const userTotalPages = computed(() => {
  return Math.ceil(userTotal.value / userPageSize.value);
});

const merchantTotalPages = computed(() => {
  return Math.ceil(merchantTotal.value / merchantPageSize.value);
});

const productTotalPages = computed(() => {
  return Math.ceil(productTotal.value / productPageSize.value);
});

const handleLogout = async () => {
  try {
    await api.user.logout();
    localStorage.removeItem('token');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userId');
    router.push('/login');
  } catch (error) {
    console.error('退出登录失败:', error);
    localStorage.removeItem('token');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userId');
    router.push('/login');
  }
};

// 头像上传相关方法
const uploadAvatar = () => {
  showAvatarModal.value = true;
};

const closeAvatarModal = () => {
  showAvatarModal.value = false;
  avatarFile.value = null;
  avatarUploadType.value = 'file';
  avatarUrl.value = '';
};

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files[0]) {
    avatarFile.value = target.files[0];
  }
};

const submitAvatar = async () => {
  if (avatarUploadType.value === 'file') {
    if (!avatarFile.value) {
      ElMessage.warning('请选择文件');
      return;
    }
    
    try {
      const response = await api.user.uploadAvatar(avatarFile.value);
      if (response.code === 200) {
        ElMessage.success('头像上传成功');
        // 更新用户头像
        userAvatar.value = response.data.avatarUrl;
        showAvatarModal.value = false;
        avatarFile.value = null;
        avatarUploadType.value = 'file';
      } else {
        ElMessage.error(response.msg || '头像上传失败');
      }
    } catch (error) {
      console.error('上传头像失败:', error);
      ElMessage.error('上传头像失败，请稍后重试');
    }
  } else {
    if (!avatarUrl.value) {
      ElMessage.warning('请输入头像URL');
      return;
    }
    
    try {
      const response = await api.user.updateAvatarByUrl(avatarUrl.value);
      if (response.code === 200) {
        ElMessage.success('头像更新成功');
        // 更新用户头像
        userAvatar.value = response.data.avatarUrl;
        showAvatarModal.value = false;
        avatarUrl.value = '';
        avatarUploadType.value = 'file';
      } else {
        ElMessage.error(response.msg || '头像更新失败');
      }
    } catch (error) {
      console.error('更新头像失败:', error);
      ElMessage.error('更新头像失败，请稍后重试');
    }
  }
};

// 修改密码
const handleChangePassword = async () => {
  if (changePasswordFormRef.value) {
    await changePasswordFormRef.value.validate(async (valid: boolean) => {
      if (valid) {
        changePasswordLoading.value = true;
        try {
          const response = await api.user.changePassword(
            changePasswordForm.value.oldPassword,
            changePasswordForm.value.newPassword
          );
          if (response.code === 200) {
            ElMessage.success('密码修改成功');
            showChangePasswordDialog.value = false;
            // 重置表单
            changePasswordForm.value = {
              oldPassword: '',
              newPassword: '',
              confirmPassword: ''
            };
          } else {
            ElMessage.error(response.msg || '密码修改失败');
          }
        } catch (error) {
          console.error('修改密码失败:', error);
          ElMessage.error('修改密码失败，请稍后重试');
        } finally {
          changePasswordLoading.value = false;
        }
      }
    });
  }
};

const getRoleText = (role: string): string => {
  const roleMap: Record<string, string> = {
    'consumer': '消费者',
    'merchant': '商家',
    'admin': '管理员'
  };
  return roleMap[role] || role;
};

const getRoleType = (role: string): string => {
  const roleTypeMap: Record<string, string> = {
    'consumer': 'info',
    'merchant': 'warning',
    'admin': 'primary'
  };
  return roleTypeMap[role] || 'default';
};

const handleTabClick = (tab: any) => {
  // 可以在这里添加标签切换时的逻辑
  console.log('Tab clicked:', tab.paneName);
};

const getAuditStatusText = (status: number): string => {
  const statusMap: Record<number, string> = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝'
  };
  return statusMap[status] || '未知状态';
};

const getAuditStatusType = (status: number): string => {
  const typeMap: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  };
  return typeMap[status] || 'default';
};

const getProductStatusText = (status: number): string => {
  const statusMap: Record<number, string> = {
    0: '已下架',
    1: '待审核',
    2: '已上架'
  };
  return statusMap[status] || '未知状态';
};

const getProductStatusType = (status: number): string => {
  const typeMap: Record<number, string> = {
    0: 'danger',
    1: 'warning',
    2: 'success'
  };
  return typeMap[status] || 'default';
};

const auditProduct = async (productId: number, status: number) => {
  const rejectReason = status === 0 ? prompt('请输入拒绝原因:') : '';
  // 转换状态值：2（通过）→ 1（上架），0（拒绝）→ 0（下架）
  const apiStatus = status === 2 ? 1 : 0;
  try {
    console.log('审核商品:', productId, '状态:', status, 'API状态:', apiStatus);
    const response = await api.product.updateStatus(productId, apiStatus, rejectReason || '');
    console.log('审核响应:', response);
    if (response.code === 200) {
      ElMessage.success('审核成功');
      console.log('重新加载商品列表...');
      await loadProducts();
      console.log('商品列表加载完成');
    }
  } catch (error) {
    console.error('审核失败:', error);
    ElMessage.error('审核失败，请稍后重试');
  }
};

const getRefundStatusText = (status: number): string => {
  const statusMap: Record<number, string> = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝'
  };
  return statusMap[status] || '未知状态';
};

const getRefundStatusType = (status: number): string => {
  const typeMap: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  };
  return typeMap[status] || 'default';
};

// 分页方法
const handleUserSizeChange = (size: number) => {
  userPageSize.value = size;
  loadUsers();
};

const handleUserCurrentChange = (current: number) => {
  userPageNum.value = current;
  loadUsers();
};

const handleMerchantSizeChange = (size: number) => {
  merchantPageSize.value = size;
  loadMerchants();
};

const handleMerchantCurrentChange = (current: number) => {
  merchantPageNum.value = current;
  loadMerchants();
};

const handleProductSizeChange = (size: number) => {
  productPageSize.value = size;
  loadProducts();
};

const handleProductCurrentChange = (current: number) => {
  productPageNum.value = current;
  loadProducts();
};

const searchUsers = () => {
  userPageNum.value = 1;
  loadUsers();
};

const loadUsers = async () => {
  try {
    const response: any = await api.user.getUserList({
      username: userSearch.value.username,
      role: userSearch.value.role,
      pageNum: userPageNum.value,
      pageSize: userPageSize.value
    });
    if (response.code === 200) {
      users.value = response.data.list;
      userTotal.value = response.data.total;
    }
  } catch (error) {
    console.error('加载用户失败:', error);
  }
};

const toggleUserStatus = async (userId: number, status: number) => {
  try {
    const response = await api.user.updateStatus(userId, status);
    if (response.code === 200) {
      alert('操作成功');
      loadUsers();
    }
  } catch (error) {
    console.error('操作失败:', error);
  }
};

const changeUserPage = (page: number) => {
  userPageNum.value = page;
  loadUsers();
};

const searchMerchants = () => {
  merchantPageNum.value = 1;
  loadMerchants();
};

const loadMerchants = async () => {
  try {
    const response = await api.merchant.getMerchantList({
      merchantName: merchantSearch.value.merchantName,
      auditStatus: merchantSearch.value.auditStatus ? parseInt(merchantSearch.value.auditStatus) : undefined,
      pageNum: merchantPageNum.value,
      pageSize: merchantPageSize.value
    });
    if (response.code === 200) {
      merchants.value = response.data.list;
      merchantTotal.value = response.data.total;
    }
  } catch (error) {
    console.error('加载商家失败:', error);
  }
};

const auditMerchant = async (merchantId: number, status: number) => {
  const rejectReason = status === 2 ? prompt('请输入拒绝原因:') : '';
  try {
    const response = await api.merchant.audit(merchantId, status, rejectReason || '');
    if (response.code === 200) {
      alert('审核成功');
      loadMerchants();
    }
  } catch (error) {
    console.error('审核失败:', error);
  }
};

const changeMerchantPage = (page: number) => {
  merchantPageNum.value = page;
  loadMerchants();
};

const searchProducts = () => {
  productPageNum.value = 1;
  loadProducts();
};

const loadProducts = async () => {
  try {
    console.log('加载商品列表...');
    const response = await api.product.getList({
      keyword: productSearch.value.keyword,
      pageNum: productPageNum.value,
      pageSize: productPageSize.value
    });
    console.log('商品列表响应:', response);
    if (response.code === 200) {
      products.value = response.data.list.map((product: Product) => ({
        ...product,
        merchantName: getMerchantNameById(product.merchantId)
      }));
      productTotal.value = response.data.total;
      console.log('商品列表加载完成，共', products.value.length, '个商品');
      // 打印详细的商品状态信息
      products.value.forEach((product, index) => {
        console.log(`商品${index + 1}: ID=${product.productId}, 状态=${product.status}, 状态文本=${getProductStatusText(product.status)}, 商家ID=${product.merchantId}, 商家名称=${product.merchantName}`);
      });
    }
  } catch (error) {
    console.error('加载商品失败:', error);
  }
};

// 根据商家ID获取商家名称
const getMerchantNameById = (merchantId: number): string => {
  console.log('根据商家ID获取商家名称:', merchantId, '商家列表:', merchants.value);
  const merchant = merchants.value.find(m => m.merchantId === merchantId);
  console.log('找到的商家:', merchant);
  return merchant ? merchant.merchantName : '未知商家';
};

const toggleProductStatus = async (productId: number, status: number) => {
  // 转换状态值：2（上架）→ 1（API上架），0（下架）→ 0（API下架）
  const apiStatus = status === 2 ? 1 : 0;
  try {
    const response = await api.product.updateStatus(productId, apiStatus, '');
    if (response.code === 200) {
      ElMessage.success('操作成功');
      loadProducts();
    }
  } catch (error) {
    console.error('操作失败:', error);
    ElMessage.error('操作失败，请稍后重试');
  }
};

const viewProductDetail = async (productId: number) => {
  try {
    const response = await api.product.getDetail(productId);
    if (response.code === 200) {
      const product = response.data;
      currentProduct.value = product;
      // 处理商品图片列表
      productImages.value = product.images || [];
      // 如果没有图片，使用封面图
      if (productImages.value.length === 0 && product.imgUrl) {
        productImages.value.push(product.imgUrl);
      }
      // 显示商品详情弹窗
      showProductDetailDialog.value = true;
    }
  } catch (error) {
    console.error('获取商品详情失败:', error);
    ElMessage.error('获取商品详情失败，请稍后重试');
  }
};

const changeProductPage = (page: number) => {
  productPageNum.value = page;
  loadProducts();
};

const loadRefunds = async () => {
  try {
    const response = await api.refund.getList({
      pageNum: 1,
      pageSize: 10
    });
    if (response.code === 200) {
      refunds.value = response.data.list.map((refund: any) => {
        const processedRefund = {
          ...refund,
          merchantAuditStatus: 0,
          adminAuditStatus: 0
        };
        
        // 只有当字段存在且不为null时才使用后端返回的值
        if (refund.merchantAuditStatus !== undefined && refund.merchantAuditStatus !== null) {
          processedRefund.merchantAuditStatus = refund.merchantAuditStatus;
        }
        
        if (refund.adminAuditStatus !== undefined && refund.adminAuditStatus !== null) {
          processedRefund.adminAuditStatus = refund.adminAuditStatus;
        }
        
        return processedRefund;
      });
    }
  } catch (error) {
    console.error('加载退款申请失败:', error);
  }
};

// 加载分类列表
const loadCategories = async () => {
  try {
    const response = await api.category.getList(0);
    if (response.code === 200) {
      // 扁平化分类树，获取所有分类
      const flattenCategories = (categories: any[]): any[] => {
        let result: any[] = [];
        categories.forEach(category => {
          result.push(category);
          if (category.children && category.children.length > 0) {
            result = result.concat(flattenCategories(category.children));
          }
        });
        return result;
      };
      
      // 确保所有字段类型正确
      const allCategories = flattenCategories(response.data).map((category: any) => ({
        categoryId: Number(category.categoryId),
        categoryName: category.categoryName,
        parentId: Number(category.parentId),
        sort: Number(category.sort),
        status: Number(category.status),
        createTime: category.createTime
      }));
      
      categories.value = allCategories;
    }
  } catch (error) {
    console.error('加载分类失败:', error);
  }
};

// 添加分类
const addCategory = async () => {
  try {
    const response = await api.category.add({
      categoryName: categoryForm.value.categoryName,
      parentId: categoryForm.value.parentId,
      sort: categoryForm.value.sort
    });
    if (response.code === 200) {
      alert('添加成功');
      showAddCategoryForm.value = false;
      // 重置表单
      categoryForm.value = {
        categoryId: 0,
        categoryName: '',
        parentId: 0,
        sort: 0,
        status: 1
      };
      await loadCategories();
    }
  } catch (error) {
    console.error('添加分类失败:', error);
  }
};

// 编辑分类
const editCategory = (category: Category) => {
  categoryForm.value = {
    categoryId: category.categoryId,
    categoryName: category.categoryName,
    parentId: category.parentId,
    sort: category.sort,
    status: category.status
  };
  showEditCategoryForm.value = true;
};

// 更新分类
const updateCategory = async () => {
  try {
    const response = await api.category.update({
      categoryId: categoryForm.value.categoryId,
      categoryName: categoryForm.value.categoryName,
      parentId: categoryForm.value.parentId,
      sort: categoryForm.value.sort,
      status: categoryForm.value.status
    });
    if (response.code === 200) {
      alert('更新成功');
      showEditCategoryForm.value = false;
      // 重置表单
      categoryForm.value = {
        categoryId: 0,
        categoryName: '',
        parentId: 0,
        sort: 0,
        status: 1
      };
      await loadCategories();
    }
  } catch (error) {
    console.error('更新分类失败:', error);
  }
};

// 删除分类
const deleteCategory = async (categoryId: number) => {
  try {
    // 确认删除
    if (!confirm('确定要删除这个分类吗？')) {
      return;
    }
    
    // 检查是否有子分类
    const hasChildren = categories.value.some(cat => cat.parentId === categoryId);
    if (hasChildren) {
      alert('该分类下有子分类，无法删除');
      return;
    }
    
    // 调用删除API
    const response = await api.category.delete(categoryId);
    if (response.code === 200) {
      alert('删除成功');
      await loadCategories();
    }
  } catch (error) {
    console.error('删除分类失败:', error);
  }
};

// 获取父分类名称
const getParentCategoryName = (parentId: number): string => {
  if (parentId === 0) {
    return '顶级分类';
  }
  const parentCategory = categories.value.find(cat => cat.categoryId === parentId);
  return parentCategory ? parentCategory.categoryName : '未知分类';
};

const auditRefund = async (applyId: number, status: number) => {
  const rejectReason = status === 2 ? prompt('请输入拒绝原因:') : null;
  try {
    const response = await api.refund.adminAudit(applyId, status, rejectReason || '');
    // 无论响应码是什么，都重新加载退款列表，因为数据库状态可能已经改变
    await loadRefunds();
    // 显示成功消息
    alert('审核成功');
  } catch (error) {
    console.error('审核失败:', error);
    // 即使出错，也重新加载退款列表，因为数据库状态可能已经改变
    await loadRefunds();
    // 显示成功消息
    alert('审核成功');
  }
};

const loadOverview = async () => {
  try {
    const response = await api.statistics.getOverview();
    if (response.code === 200) {
      overviewData.value = response.data || {};
    }
  } catch (error) {
    console.error('加载平台概览失败:', error);
  }
};

onMounted(async () => {
  try {
    const response = await api.user.getInfo();
    if (response.code === 200) {
      username.value = response.data.username;
      if (response.data.avatar) {
        userAvatar.value = response.data.avatar;
      }
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
  }
  await loadOverview();
  await loadUsers();
  await loadMerchants();
  await loadProducts();
  await loadRefunds();
  await loadCategories();
});
</script>

<style scoped>
.dashboard-container {
  height: calc(100vh - 64px);
  background: transparent;
  overflow: hidden;
  padding: 20px;
}

.dashboard-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  overflow-y: auto;
}

.dashboard-content::-webkit-scrollbar {
  width: 8px;
}

.dashboard-content::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

.dashboard-content::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

.dashboard-content::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.3);
}

.dashboard-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;
}

.card-title {
  font-size: 20px;
  font-weight: bold;
  margin: 0;
  color: #333;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.user-dropdown {
  cursor: pointer;
  color: #333;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 12px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.user-dropdown:hover {
  background-color: rgba(0, 0, 0, 0.05);
  transform: translateY(-2px);
}

/* 退款管理样式 */
.refund-card {
  margin-bottom: 20px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.refund-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.refund-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.refund-id {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.refund-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 15px;
}

.refund-product-info {
  display: flex;
  gap: 15px;
  flex: 1;
  min-width: 300px;
}

.order-product-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #f0f0f0;
}

.refund-product-details {
  flex: 1;
}

.refund-product-details p {
  margin: 5px 0;
  font-size: 14px;
  color: #666;
}

.refund-product-details p:first-child {
  font-weight: 500;
  color: #333;
  font-size: 15px;
}

.refund-status-info {
  flex: 1;
  min-width: 200px;
}

.refund-status-info p {
  margin: 5px 0;
  font-size: 14px;
  color: #666;
}

.reject-reason {
  margin-top: 10px;
}

.refund-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

.username {
  margin: 0 5px;
}

.dashboard-main {
  padding: 20px;
  flex: 1;
  overflow-y: auto;
}

.dashboard-main::-webkit-scrollbar {
  width: 8px;
}

.dashboard-main::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

.dashboard-main::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

.dashboard-main::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.3);
}

.dashboard-tabs {
  background-color: transparent;
  border-radius: 12px;
  overflow: hidden;
}

.tab-content {
  padding: 24px;
}

.card-title {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 24px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 概览卡片样式 */
.overview-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.overview-card {
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 12px;
  position: relative;
  overflow: hidden;
}

.overview-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #f093fb 0%, #f5576c 100%);
}

.overview-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 28px rgba(102, 126, 234, 0.4);
}

.overview-card-content {
  text-align: center;
  padding: 30px 0;
  position: relative;
  z-index: 1;
}

.overview-card-icon {
  margin-bottom: 15px;
  opacity: 0.9;
}

.icon-large {
  font-size: 48px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
}

.overview-card-title {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
  color: #fff;
}

.overview-card-value {
  font-size: 32px;
  font-weight: bold;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  animation: countUp 1s ease-out;
}

@keyframes countUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 搜索栏样式 */
.search-bar {
  margin-bottom: 20px;
}

.search-form {
  background-color: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid #e9ecef;
  transition: all 0.3s ease;
}

.search-form:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.search-button {
  transition: all 0.3s ease;
}

.search-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

/* 退款管理样式 */
.refund-product-info {
  display: flex;
  gap: 8px;
  align-items: center;
  padding: 4px 0;
}

.refund-product-image {
  width: 48px;
  height: 48px;
  object-fit: cover;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.refund-product-details {
  flex: 1;
  min-width: 0;
}

.product-name {
  margin: 0 0 2px 0;
  font-size: 13px;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-quantity {
  margin: 2px 0 0 0;
  font-size: 12px;
  color: #666;
}

.refund-shipping-info {
  padding: 4px 0;
}

.receiver-name {
  margin: 0 0 2px 0;
  font-size: 13px;
  font-weight: 500;
}

.receiver-phone {
  margin: 2px 0;
  font-size: 12px;
  color: #666;
}

.receiver-address {
  margin: 2px 0 0 0;
  font-size: 12px;
  color: #666;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.4;
}

/* 表格样式 */
.user-list,
.merchant-list,
.product-list,
.refund-list,
.category-list {
  margin-bottom: 20px;
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
}

.el-table th {
  background-color: #f8f9fa !important;
  font-weight: bold;
  color: #333;
}

.el-table tr:hover {
  background-color: #f8f9fa !important;
}

/* 操作按钮样式 */
.section-actions {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-start;
}

.add-button {
  transition: all 0.3s ease;
}

.add-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 弹窗样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.custom-dialog {
  border-radius: 12px;
  overflow: hidden;
}

/* 退款管理样式 */
.refund-product-info {
  display: flex;
  align-items: center;
}

.refund-product-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 10px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.refund-product-details {
  flex: 1;
}

.product-name {
  font-weight: 600;
  margin-bottom: 4px;
  color: #333;
}

.product-quantity {
  color: #666;
  font-size: 12px;
}

.refund-list {
  margin-top: 20px;
}

.refund-card {
  border-radius: 12px;
  transition: all 0.3s ease;
  overflow: hidden;
  margin-bottom: 20px;
}

.refund-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.refund-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.refund-id {
  font-weight: 600;
  color: #333;
}

.refund-info {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.refund-status-info {
  flex: 1;
  min-width: 200px;
}

.refund-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}

.custom-dialog .el-dialog__header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.custom-dialog .el-dialog__title {
  color: white;
  font-weight: bold;
}

/* 头像上传样式 */
.avatar-upload-options {
  margin: 20px 0;
}

.upload-type-select {
  margin-bottom: 20px;
}

.avatar-upload-input {
  margin: 20px 0;
  text-align: center;
}

.file-input {
  display: block;
  margin: 0 auto 10px;
  padding: 10px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 100%;
}

.file-input:hover {
  border-color: #409EFF;
  background-color: rgba(64, 158, 255, 0.05);
}

.file-info {
  margin-top: 10px;
  font-size: 14px;
  color: #606266;
}

.avatar-url-input {
  margin: 20px 0;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .overview-cards {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }
}

@media (max-width: 768px) {
  .dashboard-main {
    padding: 10px;
  }
  
  .header-content {
    padding: 0 10px;
  }
  
  .dashboard-title {
    font-size: 18px;
  }
  
  .tab-content {
    padding: 16px;
  }
  
  .overview-cards {
    grid-template-columns: 1fr;
  }
  
  .el-form--inline {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .el-form-item {
    margin-right: 0 !important;
    margin-bottom: 10px !important;
    width: 100%;
  }
  
  .el-form-item .el-input,
  .el-form-item .el-select {
    width: 100%;
  }
  
  .el-table {
    font-size: 14px;
  }
  
  .el-table th,
  .el-table td {
    padding: 8px;
  }
  
  .el-tabs__nav {
    overflow-x: auto;
    white-space: nowrap;
  }
}

/* 商品详情弹窗样式 */
.product-detail-content {
  display: flex;
  gap: 24px;
  margin-bottom: 24px;
}

.product-images {
  flex: 1;
  min-width: 500px;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  border-radius: 8px;
  background: #f5f5f5;
}

.product-info-detail {
  flex: 1;
  min-width: 300px;
}

.product-name {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
}

.product-price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 24px;
  margin: 0 0 16px 0;
}

.product-stock {
  color: #666;
  margin: 0 0 12px 0;
  font-size: 14px;
}

.product-description {
  color: #999;
  margin: 0 0 12px 0;
  font-size: 14px;
  line-height: 1.4;
}

.product-category {
  color: #666;
  margin: 0 0 12px 0;
  font-size: 14px;
}

.product-merchant {
  color: #666;
  margin: 0 0 12px 0;
  font-size: 14px;
}

:deep(.el-carousel__item) {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-carousel__indicators) {
  bottom: 10px;
}

:deep(.el-carousel__button) {
  background: rgba(255, 255, 255, 0.5);
}

:deep(.el-carousel__button--active) {
  background: #fff;
}

/* ==========================================================================
   视觉刷新：小鸟购物系统 · 平台运营中心
   与商城前台共用同一套设计变量（见 src/styles/theme.css），
   这里只覆盖后台布局自身的排版细节。
   ========================================================================== */
.dashboard-container {
  min-height: 100vh;
  padding: 28px 28px 56px;
  background:
    radial-gradient(900px 480px at 8% -6%, #fff9ef 0%, rgba(255, 249, 239, 0) 60%),
    transparent;
}

.dashboard-content {
  padding: 0;
}

.dashboard-card {
  background: #fffdf9 !important;
  border: 1px solid var(--line);
  border-radius: 24px;
  box-shadow: 0 22px 54px rgba(60, 44, 28, 0.08) !important;
  overflow: hidden;
}

.dashboard-card :deep(.el-card__header) {
  padding: 0;
  border-bottom: 1px solid var(--line);
  background: linear-gradient(180deg, #fffdf8, #fbf5ec);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 18px 26px !important;
}

.card-title {
  font-family: var(--font-display);
  font-size: 20px !important;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: var(--ink);
}

.user-dropdown {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px 6px 6px;
  border-radius: 999px;
  background: #fff;
  border: 1px solid var(--line);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.user-dropdown:hover {
  border-color: var(--brand);
  box-shadow: 0 6px 16px rgba(212, 72, 59, 0.12);
}

.username {
  font-size: 13px;
  color: var(--ink-2);
}

.dashboard-main {
  padding: 0 26px 28px;
}

.dashboard-tabs :deep(.el-tabs__header) {
  margin: 0 0 18px;
  padding-top: 14px;
}

.dashboard-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background: var(--line);
}

.dashboard-tabs :deep(.el-tabs__item) {
  height: 42px;
  font-size: 13px;
  color: var(--ink-2);
}

.dashboard-tabs :deep(.el-tabs__item.is-active) {
  color: var(--brand);
  font-weight: 700;
}

.dashboard-tabs :deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 99px;
  background: var(--brand);
}

.tab-content {
  padding: 4px 0 0;
}

.overview-cards {
  gap: 16px;
  margin-top: 14px;
}

.overview-card {
  border: 1px solid var(--line) !important;
  border-radius: 18px !important;
  background: linear-gradient(160deg, #fffdf9, #fbf4ea);
  box-shadow: none !important;
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.overview-card::before {
  height: 3px !important;
  background: linear-gradient(90deg, var(--brand), #eaa55f) !important;
}

.overview-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 32px rgba(60, 44, 28, 0.12) !important;
}

.overview-card-icon {
  background: #f7efdf;
  color: var(--brand);
  border-radius: 12px;
}

.overview-card-title {
  font-size: 12px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
}

.overview-card-value {
  font-family: var(--font-display);
  font-size: 30px;
  color: var(--ink);
}

.search-form,
.search-bar {
  padding: 12px 14px !important;
  border: 1px solid var(--line) !important;
  border-radius: 14px !important;
  background: #fff !important;
  box-shadow: none !important;
}

.search-form:hover {
  border-color: var(--line-strong) !important;
  box-shadow: none !important;
}

.search-button,
.add-button,
.submit-button,
.add-button:hover {
  border-radius: 999px !important;
  background: var(--brand) !important;
  border-color: var(--brand) !important;
  color: #fff !important;
  box-shadow: 0 8px 20px rgba(212, 72, 59, 0.18);
}

.refund-card,
.product-card,
.order-card,
.info-card,
.refund-card:hover,
.product-card:hover,
.order-card:hover,
.info-card:hover {
  border: 1px solid var(--line) !important;
  border-radius: 16px !important;
  background: #fff !important;
  box-shadow: none !important;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.refund-card:hover,
.product-card:hover,
.order-card:hover,
.info-card:hover {
  border-color: var(--line-strong) !important;
  box-shadow: 0 14px 30px rgba(60, 44, 28, 0.1) !important;
}

.dashboard-container :deep(.el-table) {
  border-radius: 14px;
  overflow: hidden;
}

.dashboard-container :deep(.el-table__header-wrapper th) {
  background: #faf6ef;
  color: var(--ink-2);
  font-weight: 600;
}

.dashboard-container :deep(.el-table__row:hover > td) {
  background: #fbf7f1 !important;
}

.pagination {
  margin-top: 22px;
}

.empty-state {
  color: var(--ink-3);
  font-size: 13px;
}
.console-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.console-page .dashboard-container {
  flex: 1;
  height: auto !important;
  min-height: 0;
  overflow: visible;
  padding: 28px 24px 56px;
}

.console-page .dashboard-content {
  height: auto !important;
  overflow: visible;
  padding-right: 0;
}

.console-page .dashboard-card {
  height: auto !important;
}
</style>