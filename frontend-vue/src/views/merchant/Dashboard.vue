<template>
  <div class="console-page">
    <AppHeader />
    <div class="dashboard-container">
    <!-- 添加商品弹窗 -->
    <el-dialog
      v-model="showAddProductForm"
      title="添加商品"
      width="600px"
      destroy-on-close
    >
      <el-form :model="productForm" @submit.prevent="addProduct" :rules="productRules" ref="productFormRef">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="productForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="productForm.price" :min="0" :step="0.01" placeholder="请输入价格" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="productForm.stock" :min="0" placeholder="请输入库存" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-cascader 
            v-model="categoryPath" 
            :options="categoryTree" 
            :props="cascaderProps" 
            @change="handleCategoryChange"
            placeholder="请选择分类"
          />
        </el-form-item>
        <el-form-item label="主图" prop="imgUrl">
          <ImageUploader v-model="productForm.imgUrl" type="products" hint="建议使用 1:1 图片；保存后会存入后端 uploads 目录" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="productForm.description" placeholder="请输入商品描述" :rows="4" />
        </el-form-item>
        <el-form-item label="图片列表">
          <div class="image-list-container">
            <div v-for="(url, index) in imageUrls" :key="index" class="image-item">
              <ImageUploader
                :model-value="url"
                type="products"
                compact
                :show-hint="false"
                @update:model-value="imageUrls[index] = $event"
              />
              <el-button type="danger" @click="removeImage(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
            <el-button type="primary" @click="addImage" style="width: 100%; margin-top: 8px;">
              <el-icon><Plus /></el-icon>
              添加图片
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showAddProductForm = false">取消</el-button>
          <el-button type="primary" @click="addProduct" :loading="loading">
            {{ loading ? '添加中...' : '添加' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 编辑商品弹窗 -->
    <el-dialog
      v-model="showEditProductForm"
      title="编辑商品"
      width="600px"
      destroy-on-close
    >
      <el-form :model="productForm" @submit.prevent="updateProduct" :rules="productRules" ref="productFormRef">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="productForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="productForm.price" :min="0" :step="0.01" placeholder="请输入价格" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="productForm.stock" :min="0" placeholder="请输入库存" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-cascader 
            v-model="categoryPath" 
            :options="categoryTree" 
            :props="cascaderProps" 
            @change="handleCategoryChange"
            placeholder="请选择分类"
          />
        </el-form-item>
        <el-form-item label="主图" prop="imgUrl">
          <ImageUploader v-model="productForm.imgUrl" type="products" hint="建议使用 1:1 图片；保存后会存入后端 uploads 目录" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="productForm.description" placeholder="请输入商品描述" :rows="4" />
        </el-form-item>
        <el-form-item label="图片列表">
          <div class="image-list-container">
            <div v-for="(url, index) in imageUrls" :key="index" class="image-item">
              <ImageUploader
                :model-value="url"
                type="products"
                compact
                :show-hint="false"
                @update:model-value="imageUrls[index] = $event"
              />
              <el-button type="danger" @click="removeImage(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
            <el-button type="primary" @click="addImage" style="width: 100%; margin-top: 8px;">
              <el-icon><Plus /></el-icon>
              添加图片
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showEditProductForm = false">取消</el-button>
          <el-button type="primary" @click="updateProduct" :loading="loading">
            {{ loading ? '更新中...' : '更新' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
    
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
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showProductDetailDialog = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
    
    <div class="dashboard-content">
      <el-card class="dashboard-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <h2 class="card-title">小鸟购物系统 · 商家工作台</h2>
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
        
        <!-- 商家入驻表单 -->
        <div v-if="!merchantInfo" class="tab-content">
          <h3 class="card-subtitle">商家入驻</h3>
          <el-form :model="merchantForm" @submit.prevent="submitMerchantInfo" :rules="merchantRules" ref="merchantFormRef" label-width="100px">
            <el-form-item label="商家名称" prop="merchantName">
              <el-input v-model="merchantForm.merchantName" placeholder="请输入商家名称" class="form-input" />
            </el-form-item>
            <el-form-item label="营业执照" prop="businessLicense">
              <ImageUploader v-model="merchantForm.businessLicense" type="licenses" hint="支持 JPG / PNG / WEBP，建议上传清晰的营业执照照片" />
            </el-form-item>
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="merchantForm.contactPerson" placeholder="请输入联系人" class="form-input" />
            </el-form-item>
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="merchantForm.contactPhone" placeholder="请输入联系电话" class="form-input" />
            </el-form-item>
            <el-form-item label="地址" prop="address">
              <el-input v-model="merchantForm.address" placeholder="请输入地址" class="form-input" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" native-type="submit" :loading="loading" class="submit-button">
                {{ loading ? '提交中...' : '提交入驻信息' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
        
        <!-- 审核中状态 -->
        <div v-else-if="merchantInfo.auditStatus === 0" class="tab-content">
          <h3 class="card-subtitle">入驻审核中</h3>
          <div class="audit-state">
            <el-empty description="您的入驻申请正在审核中，请耐心等待。" />
          </div>
        </div>
        
        <!-- 审核失败状态 -->
        <div v-else-if="merchantInfo.auditStatus === 2" class="tab-content">
          <h3 class="card-subtitle">入驻审核失败</h3>
          <div class="audit-state">
            <el-empty description="您的入驻申请审核失败，请重新提交。" />
            <div style="margin-top: 24px; text-align: center;">
              <el-button type="primary" @click="resetMerchantForm">重新提交</el-button>
            </div>
          </div>
        </div>
        
        <!-- 商家管理标签页 -->
        <el-tabs v-else v-model="activeSection" class="dashboard-tabs" @tab-click="handleTabClick">
          <!-- 商家信息 -->
          <el-tab-pane label="商家信息" name="info" :lazy="true">
            <div class="tab-content">
              <h3 class="card-subtitle">商家信息管理</h3>
              <el-form :model="merchantForm" @submit.prevent="updateMerchantInfo" :rules="merchantRules" ref="merchantFormRef" label-width="100px">
                <el-form-item label="商家名称" prop="merchantName">
                  <el-input v-model="merchantForm.merchantName" placeholder="请输入商家名称" class="form-input" />
                </el-form-item>
                <el-form-item label="营业执照" prop="businessLicense">
                  <ImageUploader v-model="merchantForm.businessLicense" type="licenses" hint="支持 JPG / PNG / WEBP，建议上传清晰的营业执照照片" />
                </el-form-item>
                <el-form-item label="联系人" prop="contactPerson">
                  <el-input v-model="merchantForm.contactPerson" placeholder="请输入联系人" class="form-input" />
                </el-form-item>
                <el-form-item label="联系电话" prop="contactPhone">
                  <el-input v-model="merchantForm.contactPhone" placeholder="请输入联系电话" class="form-input" />
                </el-form-item>
                <el-form-item label="地址" prop="address">
                  <el-input v-model="merchantForm.address" placeholder="请输入地址" class="form-input" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" native-type="submit" :loading="loading" class="submit-button">
                    {{ loading ? '更新中...' : '更新商家信息' }}
                  </el-button>
                </el-form-item>
              </el-form>
              <div v-if="merchantInfo" class="merchant-info-card">
                <el-card shadow="hover" class="info-card">
                  <template #header>
                    <div class="info-card-header">
                      <h4>当前商家信息</h4>
                      <el-tag :type="getAuditStatusType(merchantInfo.auditStatus)">
                        {{ getMerchantAuditStatusText(merchantInfo.auditStatus) }}
                      </el-tag>
                    </div>
                  </template>
                  <div class="info-item">
                    <span class="info-label">商家名称:</span>
                    <span class="info-value">{{ merchantInfo.merchantName }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">联系人:</span>
                    <span class="info-value">{{ merchantInfo.contactPerson }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">联系电话:</span>
                    <span class="info-value">{{ merchantInfo.contactPhone }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">地址:</span>
                    <span class="info-value">{{ merchantInfo.address }}</span>
                  </div>
                  <div class="info-item" v-if="merchantInfo.businessLicense">
                    <span class="info-label">营业执照:</span>
                    <div class="info-value">
                      <img
                        :src="resolveImage(merchantInfo.businessLicense, '营业执照', 0)"
                        :alt="'营业执照'"
                        class="business-license-image"
                        @error="setImageFallback($event, '营业执照', 0)"
                      />
                    </div>
                  </div>
                  <div class="info-item" v-if="merchantInfo.rejectReason">
                    <span class="info-label">拒绝原因:</span>
                    <span class="info-value reject-reason">{{ merchantInfo.rejectReason }}</span>
                  </div>
                </el-card>
              </div>
            </div>
          </el-tab-pane>
          
          <!-- 经营统计 -->
          <el-tab-pane label="经营统计" name="statistics" :lazy="true">
            <div class="tab-content">
              <div class="statistics-header">
                <el-form :inline="true" :model="dateRange" @submit.prevent="loadMerchantStatistics" class="date-form">
                  <el-form-item label="开始时间">
                    <el-date-picker v-model="dateRange.startTime" type="date" placeholder="选择日期" />
                  </el-form-item>
                  <el-form-item label="结束时间">
                    <el-date-picker v-model="dateRange.endTime" type="date" placeholder="选择日期" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="loadMerchantStatistics">
                      <el-icon><Search /></el-icon>
                      查询
                    </el-button>
                  </el-form-item>
                </el-form>
              </div>
              <div class="statistics-container">
                <el-card class="stat-card" shadow="hover">
                  <div class="stat-content">
                    <div class="stat-value">{{ merchantStats.totalOrders || 0 }}</div>
                    <div class="stat-label">总订单数</div>
                  </div>
                </el-card>
                <el-card class="stat-card" shadow="hover">
                  <div class="stat-content">
                    <div class="stat-value">¥{{ (merchantStats.totalSales || 0).toFixed(2) }}</div>
                    <div class="stat-label">总销售额</div>
                  </div>
                </el-card>
              </div>
              
              <div v-if="productSalesList.length > 0" class="sales-list">
                <h3 class="card-subtitle">商品销售明细</h3>
                <el-table :data="productSalesList" style="width: 100%" stripe border>
                  <el-table-column prop="productName" label="商品名称" />
                  <el-table-column prop="quantity" label="销售数量" />
                  <el-table-column label="销售金额">
                    <template #default="scope">
                      ¥{{ (typeof scope.row.salesAmount === 'number' ? scope.row.salesAmount : 0).toFixed(2) }}
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </el-tab-pane>
          
          <!-- 商品管理 -->
          <el-tab-pane label="商品管理" name="products" :lazy="true">
            <div class="tab-content">
              <div class="section-actions">
                <el-button type="primary" @click="showAddProductForm = true">
                  <el-icon><Plus /></el-icon>
                  添加商品
                </el-button>
              </div>
              <div class="product-list">
                <el-card 
                  v-for="product in products" 
                  :key="product.productId" 
                  class="product-card"
                  :body-style="{ padding: '20px' }"
                  shadow="hover"
                >
                  <template #header>
                    <div class="product-card-header">
                      <h3>{{ product.productName || product.name }}</h3>
                      <el-tag :type="getProductStatusType(product.status)" effect="dark">
                        {{ getProductStatusText(product.status) }}
                      </el-tag>
                    </div>
                  </template>
                  <img
                    :src="resolveImage(product.cover_img || product.imgUrl, product.productName, product.productId)"
                    :alt="product.productName"
                    class="product-image"
                    @error="setImageFallback($event, product.productName, product.productId)"
                  />
                  <div class="product-info">
                    <p class="product-price">¥{{ (typeof product.price === 'number' ? product.price : 0).toFixed(2) }}</p>
                    <p class="product-stock">库存: {{ product.stock }}</p>
                  </div>
                  <div class="product-actions">
                    <el-button type="primary" @click="viewProductDetail(product.productId)">
                      <el-icon><View /></el-icon>
                      查看详情
                    </el-button>
                    <el-button type="primary" @click="editProduct(product.productId)">
                      <el-icon><Edit /></el-icon>
                      编辑
                    </el-button>
                  </div>
                </el-card>
              </div>
              <div class="pagination">
                <el-pagination
                  v-model:current-page="pageNum"
                  v-model:page-size="pageSize"
                  :page-sizes="[10, 20, 50, 100]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="total"
                  @size-change="handleSizeChange"
                  @current-change="handleCurrentChange"
                  background
                />
              </div>
            </div>
          </el-tab-pane>
          
          <!-- 订单管理 -->
          <el-tab-pane label="订单管理" name="orders" :lazy="true">
            <div class="tab-content">
              <div class="order-list">
                <el-card 
                  v-for="order in orders" 
                  :key="order.orderId" 
                  class="order-card"
                  :body-style="{ padding: '20px' }"
                  shadow="hover"
                >
                  <div class="order-header">
                    <span class="order-id">订单号: {{ order.orderId }}</span>
                    <el-tag :type="getOrderStatusType(order.status)" effect="dark">
                      {{ getOrderStatusText(order.status) }}
                    </el-tag>
                  </div>
                  <div class="order-info">
                    <div class="order-product-info">
                      <img
                        :src="resolveImage(order.imgUrl || order.cover_img, order.productName, 0)"
                        :alt="order.productName"
                        class="order-product-image"
                        @error="setImageFallback($event, order.productName, 0)"
                      />
                      <div class="order-product-details">
                        <p>商品: {{ order.productName }}</p>
                        <p>单价: ¥{{ (typeof order.price === 'number' ? order.price : 0).toFixed(2) }}</p>
                        <p>数量: {{ typeof order.quantity === 'number' ? order.quantity : 0 }}</p>
                      </div>
                    </div>
                    <div class="order-shipping-info">
                      <p>收货人: {{ order.receiverName }}</p>
                      <p>收货电话: {{ order.receiverPhone }}</p>
                      <p>收货地址: {{ order.receiverAddress }}</p>
                      <p v-if="(order.status === 2 || order.status === 3) && order.logisticsNo">物流单号: {{ order.logisticsNo }}</p>
                    </div>
                  </div>
                  <div class="order-actions">
                    <el-button v-if="order.status === 1" type="primary" @click="shipOrder(order.orderId)">
                      <el-icon><Van /></el-icon>
                      发货
                    </el-button>
                  </div>
                </el-card>
              </div>
            </div>
          </el-tab-pane>
          
          <!-- 退款管理 -->
          <el-tab-pane label="退款管理" name="refunds" :lazy="true">
            <div class="tab-content">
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
                      <p>商家审核: {{ getAuditStatusText(refund.merchantAuditStatus) }}</p>
                      <p>管理员审核: {{ getAuditStatusText(refund.adminAuditStatus) }}</p>
                    </div>
                  </div>
                  <div class="refund-actions" v-if="refund.merchantAuditStatus === 0">
                    <el-button type="primary" @click="handleRefundAudit(refund.applyId, 1)">
                      同意退款
                    </el-button>
                    <el-button type="danger" @click="handleRefundAudit(refund.applyId, 2)">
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
        </el-tabs>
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
import type { Product, Order, Merchant, Category } from '../../types';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowDown, SwitchButton, Search, Plus, Edit, Van, Delete, View, Picture } from '@element-plus/icons-vue';
import { resolveImage, setImageFallback } from '../../utils/format';
import { avatar as sessionAvatar } from '../../store/session';
import AppHeader from '../../components/layout/AppHeader.vue';
import AppFooter from '../../components/layout/AppFooter.vue';
import ImageUploader from '../../components/common/ImageUploader.vue';

const router = useRouter();
const route = useRoute();
const username = ref('');
const userAvatar = ref(sessionAvatar.value || '');

// 头像上传相关
const showAvatarModal = ref(false);
const avatarFile = ref<File | null>(null);
const avatarUploadType = ref('file'); // 'file' 或 'url'
const avatarUrl = ref('');
const merchantInfo = ref<Merchant | null>(null);
const products = ref<Product[]>([]);
const orders = ref<any[]>([]);
const refunds = ref<any[]>([]);
const categories = ref<Category[]>([]);
const categoryTree = ref<CategoryNode[]>([]);
const categoryPath = ref<number[]>([]);
const cascaderProps = {
  value: 'categoryId',
  label: 'categoryName',
  children: 'children'
};
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const loading = ref(false);

// 页面状态
const activeSection = ref('statistics');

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
const merchantFormRef = ref();
const productFormRef = ref();

// 商家统计数据
const merchantStats = ref({
  totalOrders: 0,
  totalSales: 0,
  totalProducts: 0,
  totalRefunds: 0
});

// 日期范围
const dateRange = ref({
  startTime: '',
  endTime: ''
});

// 商品销售列表
const productSalesList = ref<any[]>([]);

const merchantForm = ref({
  merchantName: '',
  businessLicense: '',
  contactPerson: '',
  contactPhone: '',
  address: ''
});

const productForm = ref({
  name: '',
  price: 0,
  stock: 0,
  categoryId: 0,
  merchantId: 0,
  imgUrl: '',
  description: '',
  imageList: ''
});

// 图片列表数组，用于UI展示和操作
const imageUrls = ref<string[]>([]);

const showAddProductForm = ref(false);
const showEditProductForm = ref(false);
const showProductDetailDialog = ref(false);
const editingProductId = ref(0);
const currentProduct = ref<any>(null);
const productImages = ref<string[]>([]);

// 表单验证规则
const merchantRules = {
  merchantName: [
    { required: true, message: '请输入商家名称', trigger: 'blur' }
  ],
  businessLicense: [
    { required: true, message: '请上传营业执照', trigger: 'change' }
  ],
  contactPerson: [
    { required: true, message: '请输入联系人', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入地址', trigger: 'blur' }
  ]
};

const productRules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  imgUrl: [
    { required: true, message: '请上传商品主图', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' }
  ]
};

const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value);
});

const handleLogout = async () => {
  try {
    await api.user.logout();
    localStorage.removeItem('token');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userId');
    localStorage.removeItem('user');
    router.push('/login');
  } catch (error) {
    console.error('退出登录失败:', error);
    localStorage.removeItem('token');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userId');
    localStorage.removeItem('user');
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
    0: 'warning',
    1: 'info',
    2: 'success'
  };
  return typeMap[status] || 'default';
};

const getOrderStatusText = (status: number): string => {
  const statusMap: Record<number, string> = {
    0: '待支付',
    1: '待发货',
    2: '待收货',
    3: '已完成',
    4: '已取消',
    5: '退款中',
    6: '已退款'
  };
  return statusMap[status] || '未知状态';
};

const getOrderStatusType = (status: number): string => {
  const typeMap: Record<number, string> = {
    0: 'warning',
    1: 'primary',
    2: 'info',
    3: 'success',
    4: 'danger',
    5: 'warning',
    6: 'success'
  };
  return typeMap[status] || 'default';
};

const getAuditStatusText = (status: number): string => {
  const statusMap: Record<number, string> = {
    0: '待审核',
    1: '同意',
    2: '拒绝'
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

const getMerchantAuditStatusText = (status: number): string => {
  const statusMap: Record<number, string> = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝'
  };
  return statusMap[status] || '未知状态';
};

const handleSizeChange = (size: number) => {
  pageSize.value = size;
  loadProducts();
};

const handleCurrentChange = (current: number) => {
  pageNum.value = current;
  loadProducts();
};

const submitMerchantInfo = async () => {
  loading.value = true;
  const userId = parseInt(localStorage.getItem('userId') || '0');
  
  try {
    const response = await api.merchant.submit({
      userId,
      ...merchantForm.value
    });
    if (response.code === 200) {
      ElMessage.success(response.msg || '提交成功，等待审核');
      await loadMerchantInfo();
    }
  } catch (error) {
    console.error('提交失败:', error);
    ElMessage.error('提交失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

const resetMerchantForm = () => {
  merchantInfo.value = null;
  merchantForm.value = {
    merchantName: '',
    businessLicense: '',
    contactPerson: '',
    contactPhone: '',
    address: ''
  };
};

const updateMerchantInfo = async () => {
  loading.value = true;
  const userId = parseInt(localStorage.getItem('userId') || '0');
  
  try {
    const response = await api.merchant.submit({
      userId,
      ...merchantForm.value
    });
    if (response.code === 200) {
      ElMessage.success(response.msg || '更新成功，等待审核');
      await loadMerchantInfo();
    }
  } catch (error) {
    console.error('更新失败:', error);
    ElMessage.error('更新失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

const loadMerchantInfo = async () => {
  const userId = parseInt(localStorage.getItem('userId') || '0');
  try {
    const response = await api.merchant.getInfo(userId);
    if (response.code === 200) {
      merchantInfo.value = response.data;
      if (merchantInfo.value) {
        productForm.value.merchantId = merchantInfo.value.merchantId;
        // 更新商家表单，以便编辑
        merchantForm.value = {
          merchantName: merchantInfo.value.merchantName || '',
          businessLicense: merchantInfo.value.businessLicense || '',
          contactPerson: merchantInfo.value.contactPerson || '',
          contactPhone: merchantInfo.value.contactPhone || '',
          address: merchantInfo.value.address || ''
        };
      }
    }
  } catch (error) {
    console.error('获取商家信息失败:', error);
    ElMessage.error('获取商家信息失败，请稍后重试');
  }
};

const loadProducts = async () => {
  if (!merchantInfo.value) return;
  
  try {
    const response = await api.merchant.getProductList({
      merchantId: merchantInfo.value.merchantId,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    });
    if (response.code === 200) {
      if (response.data && response.data.list) {
        products.value = response.data.list;
        total.value = response.data.total;
      }
    }
  } catch (error) {
    console.error('加载商品失败:', error);
    ElMessage.error('加载商品失败，请稍后重试');
  }
};

const loadOrders = async () => {
  if (!merchantInfo.value) return;
  
  try {
    const response = await api.merchant.getOrderList({
      merchantId: merchantInfo.value.merchantId,
      pageNum: 1,
      pageSize: 10
    });
    if (response.code === 200) {
      if (response.data && response.data.list) {
        orders.value = response.data.list.map((order: any) => ({
          orderId: order.orderId,
          productName: order.productName || '商品名称',
          price: order.price,
          quantity: order.quantity,
          status: order.status,
          receiverName: order.receiverName || '',
          receiverPhone: order.receiverPhone || '',
          receiverAddress: order.receiverAddress || '',
          imgUrl: order.imgUrl,
          cover_img: order.cover_img,
          logisticsNo: order.logisticsNo
        }));
      }
    }
  } catch (error) {
    console.error('加载订单失败:', error);
    ElMessage.error('加载订单失败，请稍后重试');
  }
};

const loadMerchantStatistics = async () => {
  if (!merchantInfo.value) return;
  
  try {
    // 格式化日期为YYYY-MM-DD格式
    const formatDate = (date: any) => {
      if (!date) return '';
      if (date instanceof Date) {
        return date.toISOString().split('T')[0];
      }
      return date;
    };
    
    const response = await api.statistics.getMerchantStatistics(
      merchantInfo.value.merchantId,
      formatDate(dateRange.value.startTime),
      formatDate(dateRange.value.endTime)
    );
    if (response.code === 200) {
      // 适配后端返回的数据结构
      merchantStats.value = {
        totalOrders: response.data?.totalOrder || 0,
        totalSales: response.data?.totalSales || 0,
        totalProducts: 0,
        totalRefunds: 0
      };
      // 存储商品销售列表
      productSalesList.value = response.data?.productSalesList || [];
    }
  } catch (error) {
    console.error('加载商家统计数据失败:', error);
    ElMessage.error('加载统计数据失败，请稍后重试');
  }
};

const loadCategories = async () => {
  try {
    // 直接取完整分类树，一次性拍平，避免旧实现「逐层递归请求」造成的 N 次请求与重复数据
    const response = await api.category.tree();
    if (response.code === 200 && response.data) {
      const allCategories: any[] = [];
      const flatten = (nodes: any[]) => {
        nodes.forEach((node) => {
          allCategories.push({
            categoryId: node.categoryId,
            categoryName: node.categoryName,
            parentId: node.parentId,
            sort: node.sort,
            status: node.status
          });
          if (node.children && node.children.length > 0) {
            flatten(node.children);
          }
        });
      };
      flatten(response.data);
      categories.value = allCategories;
      // 构建分类树
      buildCategoryTree(allCategories);
    }
  } catch (error) {
    console.error('加载分类失败:', error);
    ElMessage.error('加载分类失败，请稍后重试');
  }
};

// 构建分类树
interface CategoryNode {
  categoryId: number;
  categoryName: string;
  parentId: number;
  sort: number;
  status: number;
  children?: CategoryNode[];
}

const buildCategoryTree = (categories: any[]) => {
  const buildTree = (parentId: number): CategoryNode[] => {
    return categories
      .filter(cat => cat.parentId === parentId)
      .map(cat => {
        const children: CategoryNode[] = buildTree(cat.categoryId);
        return {
          categoryId: cat.categoryId,
          categoryName: cat.categoryName,
          parentId: cat.parentId,
          sort: cat.sort,
          status: cat.status,
          children: children.length > 0 ? children : undefined
        };
      });
  };
  categoryTree.value = buildTree(0);
};

// 处理分类选择变化
const handleCategoryChange = (value: number[]) => {
  if (value && value.length > 0) {
    // 设置最后一级分类ID为当前分类
    productForm.value.categoryId = value[value.length - 1];
  } else {
    productForm.value.categoryId = 0;
  }
};

const changePage = (page: number) => {
  pageNum.value = page;
  loadProducts();
};

// 添加图片
const addImage = () => {
  imageUrls.value.push('');
};

// 删除图片
const removeImage = (index: number) => {
  imageUrls.value.splice(index, 1);
};

// 重置图片列表
const resetImageUrls = () => {
  imageUrls.value = [];
};

const addProduct = async () => {
  loading.value = true;
  
  try {
    // 表单验证
    if (!productFormRef.value) return;
    await productFormRef.value.validate();
    
    // 验证merchantId
    if (!productForm.value.merchantId || productForm.value.merchantId <= 0) {
      ElMessage.error('商家信息未加载，请刷新页面重试');
      return;
    }
    
    // 将图片URL数组转换为逗号分隔的字符串
    productForm.value.imageList = imageUrls.value.filter(url => url.trim() !== '').join(',');
    
    const response = await api.product.add(productForm.value);
    if (response.code === 200) {
      ElMessage.success(response.msg || '添加成功');
      showAddProductForm.value = false;
      productForm.value = {
        name: '',
        price: 0,
        stock: 0,
        categoryId: 0,
        merchantId: productForm.value.merchantId,
        imgUrl: '',
        description: '',
        imageList: ''
      };
      resetImageUrls();
      await loadProducts();
    } else {
      ElMessage.error(response.msg || '添加失败');
    }
  } catch (error) {
    console.error('添加商品失败:', error);
    ElMessage.error('添加商品失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

const updateProduct = async () => {
  loading.value = true;
  
  try {
    // 将图片URL数组转换为逗号分隔的字符串
    const imageList = imageUrls.value.filter(url => url.trim() !== '').join(',');
    
    const response = await api.product.update({
      productId: editingProductId.value,
      name: productForm.value.name,
      price: productForm.value.price,
      stock: productForm.value.stock,
      categoryId: productForm.value.categoryId,
      imgUrl: productForm.value.imgUrl,
      description: productForm.value.description,
      imageList: imageList
    });
    if (response.code === 200) {
      ElMessage.success(response.msg || '更新成功');
      showEditProductForm.value = false;
      productForm.value = {
        name: '',
        price: 0,
        stock: 0,
        categoryId: 0,
        merchantId: productForm.value.merchantId,
        imgUrl: '',
        description: '',
        imageList: ''
      };
      resetImageUrls();
      editingProductId.value = 0;
      await loadProducts();
    }
  } catch (error) {
    console.error('更新商品失败:', error);
    ElMessage.error('更新商品失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

const editProduct = async (productId: number) => {
  try {
    const response = await api.product.getDetail(productId);
    if (response.code === 200) {
      const product = response.data;
      productForm.value = {
        name: product.name || '',
        price: product.price || 0,
        stock: product.stock || 0,
        categoryId: product.categoryId || 0,
        merchantId: product.merchantId || 0,
        imgUrl: product.imgUrl || '',
        description: product.description || '',
        imageList: ''
      };
      // 使用后端返回的images数组来初始化imageUrls
      imageUrls.value = product.images || [];
      // 设置分类路径
      await setCategoryPath(product.categoryId || 0);
      editingProductId.value = productId;
      showEditProductForm.value = true;
    }
  } catch (error) {
    console.error('加载商品详情失败:', error);
    ElMessage.error('加载商品详情失败，请稍后重试');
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

// 设置分类路径
const setCategoryPath = async (categoryId: number) => {
  if (!categoryId) {
    categoryPath.value = [];
    return;
  }
  
  // 递归获取分类路径
  const getCategoryPath = async (id: number, path: number[] = []) => {
    // 查找当前分类
    const category = categories.value.find(cat => cat.categoryId === id);
    if (category) {
      path.unshift(category.categoryId);
      if (category.parentId > 0) {
        return await getCategoryPath(category.parentId, path);
      }
    }
    return path;
  };
  
  categoryPath.value = await getCategoryPath(categoryId);
};

const shipOrder = async (orderId: string) => {
  const logisticsNo = prompt('请输入物流单号:');
  if (!logisticsNo) return;
  
  try {
    const response = await api.order.updateStatus(orderId, 2, logisticsNo);
    if (response.code === 200) {
      ElMessage.success(response.msg || '发货成功');
      await loadOrders();
    }
  } catch (error) {
    console.error('发货失败:', error);
    ElMessage.error('发货失败，请稍后重试');
  }
};

const handleTabClick = (tab: any) => {
  // 当切换到不同标签时，根据需要加载数据
  switch (tab.props.name) {
    case 'products':
      loadProducts();
      break;
    case 'orders':
      loadOrders();
      break;
    case 'refunds':
      loadRefunds();
      break;
    case 'statistics':
      loadMerchantStatistics();
      break;
    default:
      break;
  }
};

const loadRefunds = async () => {
  if (!merchantInfo.value) return;
  
  try {
    const response = await api.refund.getList({
      pageNum: 1,
      pageSize: 10
    });
    if (response.code === 200) {
      if (response.data && response.data.list) {
        refunds.value = response.data.list;
      }
    }
  } catch (error) {
    console.error('加载退款申请失败:', error);
    ElMessage.error('加载退款申请失败，请稍后重试');
  }
};

const handleRefundAudit = async (applyId: number, status: number) => {
  try {
    const response = await api.refund.merchantAudit(applyId, status);
    if (response.code === 200) {
      ElMessage.success('审核操作成功');
      await loadRefunds();
    } else {
      ElMessage.error(response.msg || '审核操作失败');
    }
  } catch (error) {
    console.error('审核退款申请失败:', error);
    ElMessage.error('审核退款申请失败，请稍后重试');
  }
};

const getRefundStatusText = (status: number): string => {
  const statusMap: Record<number, string> = {
    0: '待审核',
    1: '已通过',
    2: '已驳回'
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
  await loadMerchantInfo();
  await loadMerchantStatistics();
  await loadCategories();
});
</script>

<style scoped>
.dashboard-container {
  height: 100vh;
  background: transparent;
  padding: 24px;
  overflow: hidden;
}

.dashboard-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  overflow-y: auto;
  padding-right: 8px;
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
  border-radius: 16px;
  overflow: hidden;
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;
}

.card-title {
  font-size: 20px;
  font-weight: 700;
  margin: 0;
  color: #303133;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-dropdown {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.user-dropdown:hover {
  background-color: rgba(0, 0, 0, 0.05);
}

.username {
  font-weight: 500;
  color: #303133;
}

/* 标签页样式 */
.dashboard-tabs {
  margin-top: 20px;
}

:deep(.el-tabs__header) {
  margin-bottom: 20px;
}

:deep(.el-tabs__active-bar) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  height: 3px;
}

:deep(.el-tab-pane) {
  padding: 0;
}

.tab-content {
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(-10px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 入驻表单样式 */
.form-input {
  width: 100%;
  max-width: 500px;
  border-radius: 8px;
}

.submit-button {
  border-radius: 24px;
  padding: 10px 30px;
  font-weight: 600;
}

/* 审核状态样式 */
.audit-state {
  padding: 40px 0;
  text-align: center;
}

/* 统计数据样式 */
.statistics-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.date-form {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.statistics-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 12px;
  overflow: hidden;
}

.stat-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 28px rgba(102, 126, 234, 0.4);
}

.stat-content {
  text-align: center;
  padding: 24px 0;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 12px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

/* 销售列表样式 */
.sales-list {
  margin-top: 32px;
}

.card-subtitle {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #303133;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 12px;
}

/* 商品管理样式 */
.section-actions {
  margin-bottom: 24px;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.product-card {
  border-radius: 12px;
  transition: all 0.3s ease;
  overflow: hidden;
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.15);
}

.product-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.product-card-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.product-image {
  width: 100%;
  height: 220px;
  object-fit: cover;
  border-radius: 8px;
  margin: 16px 0;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.product-image:hover {
  transform: scale(1.03);
}

.product-info {
  margin-bottom: 16px;
}

.product-price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 18px;
  margin: 10px 0;
}

.product-stock {
  color: #666;
  margin: 10px 0;
  font-size: 14px;
}

.product-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

/* 商家信息管理样式 */
.merchant-info-card {
  margin-top: 32px;
}

.info-card {
  border-radius: 12px;
  transition: all 0.3s ease;
  overflow: hidden;
}

.info-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.info-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;
}

.info-card-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.info-item {
  display: flex;
  margin: 12px 0;
  align-items: flex-start;
}

.info-label {
  width: 100px;
  font-weight: 600;
  color: #606266;
  flex-shrink: 0;
}

.info-value {
  flex: 1;
  color: #303133;
  word-break: break-word;
}

.reject-reason {
  color: #f56c6c;
}

/* 营业执照图片样式 */
.business-license-image {
  max-width: 100%;
  max-height: 200px;
  border-radius: 4px;
  margin-top: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 订单管理样式 */
.order-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.order-card {
  border-radius: 12px;
  transition: all 0.3s ease;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.order-id {
  font-weight: 600;
  color: #303133;
}

.order-info {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.order-product-info {
  display: flex;
  gap: 16px;
  flex: 1;
  min-width: 300px;
}

.order-product-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.order-product-details {
  flex: 1;
}

.order-shipping-info {
  flex: 1;
  min-width: 250px;
}

.order-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}

/* 退款管理样式 */
.refund-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.refund-card {
  border-radius: 12px;
  transition: all 0.3s ease;
  overflow: hidden;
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
  color: #303133;
}

.refund-info {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.refund-product-info {
  display: flex;
  gap: 16px;
  flex: 1;
  min-width: 300px;
}

.refund-product-details {
  flex: 1;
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

.order-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.order-id {
  font-weight: bold;
  color: #333;
  font-size: 16px;
}

.order-info {
  margin-bottom: 16px;
  font-size: 14px;
  color: #666;
}

.order-info p {
  margin: 10px 0;
}

.order-product-info {
  display: flex;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 16px;
}

.order-product-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.order-product-details {
  flex: 1;
}

.order-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

/* 弹窗样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 图片列表样式 */
.image-list-container {
  width: 100%;
}

.image-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.image-item .el-input {
  flex: 1;
  margin-right: 8px;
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

.product-name {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #303133;
}

.product-price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 24px;
  margin-bottom: 16px;
}

.product-stock {
  color: #606266;
  margin-bottom: 12px;
}

.product-description {
  color: #606266;
  margin-bottom: 12px;
  line-height: 1.5;
}

.product-category {
  color: #606266;
  margin-bottom: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .dashboard-container {
    padding: 16px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .date-form {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .statistics-container {
    grid-template-columns: 1fr;
  }
  
  .product-list {
    grid-template-columns: 1fr;
  }
  
  .product-actions {
    flex-direction: column;
  }
  
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .order-actions {
    flex-direction: column;
  }
  
  .form-input {
    max-width: 100%;
  }
  
  .product-detail-content {
    flex-direction: column;
  }
  
  .product-images {
    min-width: 100%;
  }
  
  .product-info-detail {
    min-width: 100%;
  }
}

/* ==========================================================================
   视觉刷新：小鸟购物系统 · 商家工作台
   与商城前台共用设计变量，保持后台与前台一致的暖色调与圆角语言。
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
  letter-spacing: 0.06em;
}

.card-subtitle {
  font-family: var(--font-display);
  font-size: 17px;
  letter-spacing: 0.04em;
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

.info-card,
.merchant-info-card,
.product-card,
.order-card,
.refund-card,
.stat-card {
  border: 1px solid var(--line) !important;
  border-radius: 18px !important;
  background: #fffdf9 !important;
  box-shadow: none !important;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.info-card:hover,
.product-card:hover,
.order-card:hover,
.refund-card:hover,
.stat-card:hover {
  border-color: var(--line-strong) !important;
  box-shadow: 0 16px 32px rgba(60, 44, 28, 0.1) !important;
  transform: translateY(-2px);
}

.info-label {
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
}

.info-value {
  font-size: 14px;
  color: var(--ink);
}

.stat-card {
  background: linear-gradient(160deg, #fffdf9, #fbf4ea) !important;
}

.stat-label {
  font-size: 12px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
}

.stat-value {
  font-family: var(--font-display);
  font-size: 30px;
  color: var(--brand);
}

.statistics-header,
.date-form {
  background: transparent !important;
  border: 0 !important;
  box-shadow: none !important;
}

.submit-button,
.product-actions :deep(.el-button--primary) {
  border-radius: 999px !important;
  background: var(--brand) !important;
  border-color: var(--brand) !important;
  box-shadow: 0 8px 20px rgba(212, 72, 59, 0.18);
}

.sales-list {
  border: 1px solid var(--line);
  border-radius: 16px;
  overflow: hidden;
}

.product-list,
.order-list,
.refund-list {
  gap: 14px;
}

.audit-state {
  border-radius: 999px;
  padding: 4px 12px;
  font-size: 12px;
}

.pagination {
  margin-top: 22px;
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