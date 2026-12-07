/** 全局类型定义（与后端 VO 保持一致，多余字段用可选属性兜底） */

export interface ApiResult<T = unknown> {
  code: number
  msg: string
  data: T
}

export interface PageResult<T> {
  total: number
  list: T[]
  pageNum: number
  pageSize: number
}

export type Role = 'consumer' | 'merchant' | 'admin'

export interface User {
  userId: number
  username: string
  role: Role | string
  roleLabel?: string
  phone?: string
  email?: string
  avatar?: string
  status?: number
  createTime?: string
}

export interface LoginResult {
  token: string
  user: User
  sysUser?: User
}

export interface Category {
  categoryId: number
  parentId: number
  categoryName: string
  sort: number
  status: number
  children?: Category[]
}

export interface Product {
  productId: number
  name: string
  productName?: string
  price: number
  stock: number
  categoryId?: number
  categoryName?: string
  merchantId?: number
  merchantName?: string
  imgUrl: string
  description?: string
  status: number
  statusText?: string
  images?: string[]
  createTime?: string
}

export interface CartItem {
  cartId: number
  productId: number
  productName: string
  imgUrl: string
  price: number
  quantity: number
  stock: number
  subtotal: number
  merchantId: number
  merchantName: string
  productStatus: number
  available: boolean
  unavailableReason?: string
}

export interface OrderItem {
  itemId: number
  productId: number
  productName: string
  productImg: string
  price: number
  quantity: number
  totalPrice: number
}

export interface Order {
  orderId: string
  userId: number
  status: number
  statusText?: string
  totalAmount: number
  payAmount: number
  payType?: string
  payNo?: string
  payTime?: string
  logisticsNo?: string
  receiverName: string
  receiverPhone: string
  receiverAddress: string
  createTime: string
  merchantId?: number
  merchantName?: string
  items: OrderItem[]
  itemCount?: number
  productName?: string
  imgUrl?: string
  price?: number
  quantity?: number
}

export interface PayRecord {
  recordId: number
  orderId: string
  payNo: string
  payAmount: number
  payType: string
  payTime: string
  createTime: string
}

export interface Refund {
  applyId: number
  orderId: string
  userId: number
  refundAmount: number
  reason: string
  status: number
  statusText?: string
  merchantAuditStatus?: number
  adminAuditStatus?: number
  rejectReason?: string
  createTime: string
  updateTime?: string
  productName?: string
  productImg?: string
  quantity?: number
  price?: number
  receiverName?: string
  receiverPhone?: string
  receiverAddress?: string
}

export interface UserAddress {
  addressId: number
  userId: number
  receiverName: string
  receiverPhone: string
  receiverAddress: string
  isDefault: number
  createTime?: string
}

export interface Merchant {
  merchantId: number
  userId: number
  merchantName: string
  businessLicense?: string
  contactPerson: string
  contactPhone: string
  address?: string
  auditStatus: number
  rejectReason?: string
  createTime?: string
}

export interface Overview {
  totalUser: number
  totalMerchant: number
  totalProduct: number
  totalOrder: number
  totalSales: number
  todayOrder?: number
  todaySales?: number
  pendingMerchant?: number
  pendingRefund?: number
}
