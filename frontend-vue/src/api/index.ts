import http, { toForm } from './http'
import type { ApiResult } from '../types'

/**
 * 兼容层：保留旧版后台页面（admin / merchant / checkout）使用的 `api.xxx.yyy` 调用方式。
 *
 * - 返回值仍是完整的 `{code, msg, data}`，方便旧代码用 `response.code` 判断；
 * - 新增页面请优先使用 `src/api/shop.ts` 中的强类型接口。
 */
const post = <T = unknown>(url: string, data: Record<string, unknown>) =>
  http.post<ApiResult<T>>(url, toForm(data)).then((res) => res.data)

const postParams = <T = unknown>(url: string, params: Record<string, unknown>) =>
  http.post<ApiResult<T>>(url, null, { params }).then((res) => res.data)

const get = <T = unknown>(url: string, params?: Record<string, unknown>) =>
  http.get<ApiResult<T>>(url, { params }).then((res) => res.data)

export const userApi = {
  login: (params: { username: string; password: string }) => post('/user/login', params),
  register: (params: { username: string; password: string; role: string; phone: string }) =>
    post('/user/register', params),
  getInfo: () => get('/user/info'),
  logout: () => post('/user/logout', {}),
  updateStatus: (userId: number, status: number) => post('/user/updateStatus', { userId, status }),
  getUserList: (params: { username?: string; role?: string; pageNum: number; pageSize: number }) =>
    get('/user/list', params),
  uploadAvatar: (file: File) => {
    const data = new FormData()
    data.append('file', file)
    return http
      .post<ApiResult<{ avatarUrl: string }>>('/user/uploadAvatar', data)
      .then((res) => res.data)
  },
  updateAvatarByUrl: (avatarUrl: string) => post('/user/updateAvatarByUrl', { avatarUrl }),
  changePassword: (oldPassword: string, newPassword: string) =>
    post('/user/changePassword', { oldPassword, newPassword }),
  updateInfo: (phone: string) => post('/user/updateInfo', { phone }),
  address: {
    getList: () => get('/user/address/list'),
    add: (params: { receiverName: string; receiverPhone: string; receiverAddress: string; isDefault: number }) =>
      post('/user/address/add', params),
    update: (params: {
      addressId: number
      receiverName: string
      receiverPhone: string
      receiverAddress: string
      isDefault: number
    }) => post('/user/address/update', params),
    delete: (addressId: number) => post('/user/address/delete', { addressId }),
    setDefault: (addressId: number) => post('/user/address/setDefault', { addressId }),
  },
}

export const merchantApi = {
  submit: (params: {
    userId?: number
    merchantName: string
    businessLicense: string
    contactPerson: string
    contactPhone: string
    address: string
  }) => post('/merchant/submit', params),
  audit: (merchantId: number, auditStatus: number, rejectReason: string) =>
    post('/merchant/audit', { merchantId, auditStatus, rejectReason }),
  getMerchantList: (params: { merchantName?: string; auditStatus?: number; pageNum: number; pageSize: number }) =>
    get('/merchant/list', params),
  getInfo: (_userId?: number) => get('/merchant/info'),
  getProductList: (params: { merchantId?: number; status?: number; pageNum: number; pageSize: number }) =>
    get('/merchant/product/list', { status: params.status, pageNum: params.pageNum, pageSize: params.pageSize }),
  getOrderList: (params: { merchantId?: number; status?: number; pageNum: number; pageSize: number }) =>
    get('/merchant/order/list', { status: params.status, pageNum: params.pageNum, pageSize: params.pageSize }),
}

export const categoryApi = {
  add: (params: { categoryName: string; parentId: number; sort: number }) => post('/category/add', params),
  update: (params: { categoryId: number; categoryName: string; parentId: number; sort: number; status: number }) =>
    post('/category/update', params),
  delete: (categoryId: number) => post('/category/delete', { categoryId }),
  // 旧的 getList 现在返回完整分类树（后台页面用 children 字段拍平）
  getList: (_parentId?: number) => get('/category/tree'),
  tree: () => get('/category/tree'),
}

export const productApi = {
  // 后台需要看到待审核/已下架商品，因此走管理员接口
  getList: (params: { keyword?: string; categoryId?: number; status?: number; pageNum: number; pageSize: number }) =>
    get('/product/admin/list', params),
  getDetail: (productId: number) => get(`/product/${productId}`),
  add: (params: {
    name: string
    price: number
    stock: number
    categoryId: number
    merchantId?: number
    imgUrl: string
    description: string
    imageList?: string
  }) => {
    const data: Record<string, unknown> = { ...params }
    delete data.merchantId
    if (typeof params.imageList === 'string') {
      data.imageList = params.imageList.split(',').map((s) => s.trim()).filter(Boolean)
    }
    return post('/product/add', data)
  },
  update: (params: {
    productId: number
    name?: string
    price?: number
    stock?: number
    categoryId?: number
    imgUrl?: string
    description?: string
    imageList?: string
  }) => {
    const data: Record<string, unknown> = { ...params }
    if (typeof params.imageList === 'string') {
      data.imageList = params.imageList.split(',').map((s) => s.trim()).filter(Boolean)
    }
    return post('/product/update', data)
  },
  updateStatus: (productId: number, status: number, _rejectReason?: string) =>
    post('/product/updateStatus', { productId, status }),
}

export const orderApi = {
  create: (params: {
    productId: number
    quantity: number
    receiverName: string
    receiverPhone: string
    receiverAddress: string
  }) => post('/order/create', params),
  getList: (params: { userId?: number; status?: number; pageNum: number; pageSize: number }) =>
    get('/order/list', { status: params.status, pageNum: params.pageNum, pageSize: params.pageSize }),
  updateStatus: (orderId: string, status: number, logisticsNo: string) =>
    post('/order/updateStatus', { orderId, status, logisticsNo }),
  refund: (orderId: string, reason: string) => post('/order/refund', { orderId, reason }),
  confirmReceipt: (orderId: string) => post('/order/confirmReceipt', { orderId }),
  cancel: (orderId: string) => post('/order/cancel', { orderId }),
}

export const refundApi = {
  merchantAudit: (applyId: number, status: number) => postParams('/refund/merchant/audit', { applyId, status }),
  adminAudit: (applyId: number, status: number, rejectReason: string) =>
    postParams('/refund/admin/audit', { applyId, status, rejectReason }),
  getList: (params: { userId?: number; orderId?: string; status?: number; pageNum: number; pageSize: number }) =>
    get('/refund/list', { orderId: params.orderId, status: params.status, pageNum: params.pageNum, pageSize: params.pageSize }),
}

export const payApi = {
  payOrder: (orderId: string, payType: string) => post('/pay/payOrder', { orderId, payType }),
  getRecord: (orderId: string) => get('/pay/record', { orderId }),
}

export const statisticsApi = {
  getOverview: () => get('/statistics/overview'),
  getMerchantStatistics: (_merchantId: number, startTime?: string, endTime?: string) =>
    get('/statistics/merchant', { startTime, endTime }),
}

export const cartApi = {
  add: (params: { userId?: number; productId: number; quantity: number }) =>
    post('/cart/add', { productId: params.productId, quantity: params.quantity }),
  getList: (_userId?: number) => get('/cart/list'),
  update: (cartId: number, quantity: number) => post('/cart/update', { cartId, quantity }),
  delete: (cartId: number) => post('/cart/delete', { cartId }),
  count: () => get('/cart/count'),
}

export const favoriteApi = {
  add: (productId: number) => post('/favorite/add', { productId }),
  remove: (productId: number) => post('/favorite/remove', { productId }),
  getList: (params: { pageNum: number; pageSize: number }) => get('/favorite/list', params),
  check: (productId: number) => get('/favorite/check', { productId }),
}

export default {
  user: userApi,
  merchant: merchantApi,
  category: categoryApi,
  product: productApi,
  order: orderApi,
  refund: refundApi,
  pay: payApi,
  statistics: statisticsApi,
  cart: cartApi,
  favorite: favoriteApi,
}
