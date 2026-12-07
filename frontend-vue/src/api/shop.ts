import { request, toForm } from './http'
import type {
  CartItem,
  Category,
  LoginResult,
  Merchant,
  Order,
  PageResult,
  PayRecord,
  Product,
  Refund,
  User,
  UserAddress,
} from '../types'

/**
 * 商城前台使用的强类型 API。
 *
 * 所有方法都返回「解包后的业务数据」，失败时 http 层已经弹出提示并抛出异常，
 * 页面里只需要 try/catch 处理后续逻辑即可。
 */

export const authApi = {
  login: (username: string, password: string) =>
    request<LoginResult>({
      url: '/user/login',
      method: 'post',
      data: toForm({ username, password }),
    }),

  register: (username: string, password: string, role: string, phone: string, email: string) =>
    request<User>({
      url: '/user/register',
      method: 'post',
      data: toForm({ username, password, role, phone, email }),
    }),

  logout: () => request<void>({ url: '/user/logout', method: 'post' }),

  info: () => request<User>({ url: '/user/info' }),
}

/** 找回密码：邮箱验证码 */
export const passwordApi = {
  sendCode: (email: string) =>
    request<{ devMode: boolean; expireMinutes: number; resendSeconds: number }>({
      url: '/user/password/sendCode',
      method: 'post',
      data: toForm({ email }),
    }),

  reset: (email: string, code: string, newPassword: string) =>
    request<void>({
      url: '/user/password/reset',
      method: 'post',
      data: toForm({ email, code, newPassword }),
    }),
}

export const userApi = {
  changePassword: (oldPassword: string, newPassword: string) =>
    request<void>({ url: '/user/changePassword', method: 'post', data: toForm({ oldPassword, newPassword }) }),

  updatePhone: (phone: string) =>
    request<void>({ url: '/user/updateInfo', method: 'post', data: toForm({ phone }) }),

  updateEmail: (email: string) =>
    request<void>({ url: '/user/updateEmail', method: 'post', data: toForm({ email }) }),

  uploadAvatar: (file: File) => {
    const data = new FormData()
    data.append('file', file)
    return request<{ avatarUrl: string }>({ url: '/user/uploadAvatar', method: 'post', data })
  },

  updateAvatarByUrl: (avatarUrl: string) =>
    request<{ avatarUrl: string }>({ url: '/user/updateAvatarByUrl', method: 'post', data: toForm({ avatarUrl }) }),
}

/** 本地图片上传：返回 /uploads/... 相对地址 */
export const uploadApi = {
  image: (file: File, type: 'products' | 'licenses' | 'misc' = 'products') => {
    const data = new FormData()
    data.append('file', file)
    data.append('type', type)
    return request<{ url: string }>({ url: '/upload/image', method: 'post', data })
  },
}

export const addressApi = {  list: () => request<UserAddress[]>({ url: '/user/address/list' }),
  add: (payload: { receiverName: string; receiverPhone: string; receiverAddress: string; isDefault: number }) =>
    request<void>({ url: '/user/address/add', method: 'post', data: toForm(payload) }),
  update: (payload: {
    addressId: number
    receiverName: string
    receiverPhone: string
    receiverAddress: string
    isDefault: number
  }) => request<void>({ url: '/user/address/update', method: 'post', data: toForm(payload) }),
  remove: (addressId: number) =>
    request<void>({ url: '/user/address/delete', method: 'post', data: toForm({ addressId }) }),
  setDefault: (addressId: number) =>
    request<void>({ url: '/user/address/setDefault', method: 'post', data: toForm({ addressId }) }),
}

export const categoryApi = {
  tree: () => request<Category[]>({ url: '/category/tree' }),
  children: (parentId = 0) => request<Category[]>({ url: '/category/list', params: { parentId } }),
}

export const productApi = {
  list: (params: { keyword?: string; categoryId?: number; sort?: string; pageNum: number; pageSize: number }) =>
    request<PageResult<Product>>({ url: '/product/list', params }),
  recommend: (limit = 8) => request<Product[]>({ url: '/product/recommend', params: { limit } }),
  detail: (productId: number) => request<Product>({ url: `/product/${productId}` }),
}

export const cartApi = {
  list: () => request<CartItem[]>({ url: '/cart/list' }),
  add: (productId: number, quantity: number) =>
    request<void>({ url: '/cart/add', method: 'post', data: toForm({ productId, quantity }) }),
  update: (cartId: number, quantity: number) =>
    request<void>({ url: '/cart/update', method: 'post', data: toForm({ cartId, quantity }) }),
  remove: (cartId: number) => request<void>({ url: '/cart/delete', method: 'post', data: toForm({ cartId }) }),
  count: () => request<{ count: number }>({ url: '/cart/count' }),
}

export const orderApi = {
  create: (payload: {
    productId: number
    quantity: number
    receiverName: string
    receiverPhone: string
    receiverAddress: string
  }) => request<Order>({ url: '/order/create', method: 'post', data: toForm(payload) }),

  createFromCart: (payload: {
    cartIds: number[]
    receiverName: string
    receiverPhone: string
    receiverAddress: string
  }) =>
    request<Order[]>({
      url: '/order/createFromCart',
      method: 'post',
      data: toForm({ cartIds: payload.cartIds, receiverName: payload.receiverName, receiverPhone: payload.receiverPhone, receiverAddress: payload.receiverAddress }),
    }),

  list: (params: { status?: number; pageNum: number; pageSize: number }) =>
    request<PageResult<Order>>({ url: '/order/list', params }),

  detail: (orderId: string) => request<Order>({ url: `/order/detail/${orderId}` }),

  cancel: (orderId: string) => request<void>({ url: '/order/cancel', method: 'post', data: toForm({ orderId }) }),

  confirmReceipt: (orderId: string) =>
    request<void>({ url: '/order/confirmReceipt', method: 'post', data: toForm({ orderId }) }),

  refund: (orderId: string, reason: string) =>
    request<void>({ url: '/order/refund', method: 'post', data: toForm({ orderId, reason }) }),
}

export const payApi = {
  payOrder: (orderId: string, payType: string) =>
    request<PayRecord>({ url: '/pay/payOrder', method: 'post', data: toForm({ orderId, payType }) }),
  payOrders: (orderIds: string[], payType: string) =>
    request<PayRecord[]>({ url: '/pay/payOrders', method: 'post', data: toForm({ orderIds, payType }) }),
  record: (orderId: string) => request<PayRecord[]>({ url: '/pay/record', params: { orderId } }),
}

export const refundApi = {
  list: (params: { orderId?: string; status?: number; pageNum: number; pageSize: number }) =>
    request<PageResult<Refund>>({ url: '/refund/list', params }),
}

export const favoriteApi = {
  add: (productId: number) => request<void>({ url: '/favorite/add', method: 'post', data: toForm({ productId }) }),
  remove: (productId: number) =>
    request<void>({ url: '/favorite/remove', method: 'post', data: toForm({ productId }) }),
  check: (productId: number) =>
    request<{ isFavorited: boolean }>({ url: '/favorite/check', params: { productId } }),
  list: (pageNum = 1, pageSize = 12) =>
    request<PageResult<Product>>({ url: '/favorite/list', params: { pageNum, pageSize } }),
}

export const merchantApi = {
  info: () => request<Merchant>({ url: '/merchant/info' }),
}
