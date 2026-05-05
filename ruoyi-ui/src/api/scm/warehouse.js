import request from '@/utils/request'

export function listWarehouse(query) {
  return request({
    url: '/scm/warehouse/list',
    method: 'get',
    params: query
  })
}

export function optionWarehouse() {
  return request({
    url: '/scm/warehouse/options',
    method: 'get'
  })
}

export function getWarehouse(warehouseId) {
  return request({
    url: '/scm/warehouse/' + warehouseId,
    method: 'get'
  })
}

export function addWarehouse(data) {
  return request({
    url: '/scm/warehouse',
    method: 'post',
    data: data
  })
}

export function updateWarehouse(data) {
  return request({
    url: '/scm/warehouse',
    method: 'put',
    data: data
  })
}

export function delWarehouse(warehouseId) {
  return request({
    url: '/scm/warehouse/' + warehouseId,
    method: 'delete'
  })
}
