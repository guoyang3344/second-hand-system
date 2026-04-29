import request from '@/utils/request'

export function getProductList(params) {
  return request({
    url: '/product/list',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/product/${id}`,
    method: 'get'
  })
}

export function getAdminProductList(params) {
  return request({
    url: '/admin/product/list',
    method: 'get',
    params
  })
}

export function publishProduct(data) {
  return request({
    url: '/admin/product/publish',
    method: 'post',
    data
  })
}

export function updateProduct(id, data) {
  return request({
    url: `/admin/product/${id}`,
    method: 'put',
    data
  })
}

export function updateProductStatus(id, status) {
  return request({
    url: `/admin/product/status/${id}`,
    method: 'put',
    params: { status }
  })
}
