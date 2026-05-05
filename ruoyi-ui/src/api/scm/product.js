import request from '@/utils/request'

export function listProduct(query) {
  return request({
    url: '/scm/product/list',
    method: 'get',
    params: query
  })
}

export function optionProduct() {
  return request({
    url: '/scm/product/options',
    method: 'get'
  })
}

export function getProduct(productId) {
  return request({
    url: '/scm/product/' + productId,
    method: 'get'
  })
}

export function addProduct(data) {
  return request({
    url: '/scm/product',
    method: 'post',
    data: data
  })
}

export function updateProduct(data) {
  return request({
    url: '/scm/product',
    method: 'put',
    data: data
  })
}

export function delProduct(productId) {
  return request({
    url: '/scm/product/' + productId,
    method: 'delete'
  })
}
