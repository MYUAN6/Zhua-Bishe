import request from '@/utils/request'

export function listSupplier(query) {
  return request({
    url: '/scm/supplier/list',
    method: 'get',
    params: query
  })
}

export function optionSupplier() {
  return request({
    url: '/scm/supplier/options',
    method: 'get'
  })
}

export function getSupplier(supplierId) {
  return request({
    url: '/scm/supplier/' + supplierId,
    method: 'get'
  })
}

export function addSupplier(data) {
  return request({
    url: '/scm/supplier',
    method: 'post',
    data: data
  })
}

export function updateSupplier(data) {
  return request({
    url: '/scm/supplier',
    method: 'put',
    data: data
  })
}

export function delSupplier(supplierId) {
  return request({
    url: '/scm/supplier/' + supplierId,
    method: 'delete'
  })
}
