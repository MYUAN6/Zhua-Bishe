import request from '@/utils/request'

export function listSales(query) {
  return request({
    url: '/scm/sales/list',
    method: 'get',
    params: query
  })
}

export function getSales(salesId) {
  return request({
    url: '/scm/sales/' + salesId,
    method: 'get'
  })
}

export function addSales(data) {
  return request({
    url: '/scm/sales',
    method: 'post',
    data: data
  })
}

export function updateSales(data) {
  return request({
    url: '/scm/sales',
    method: 'put',
    data: data
  })
}

export function delSales(salesId) {
  return request({
    url: '/scm/sales/' + salesId,
    method: 'delete'
  })
}

export function approveSales(salesId) {
  return request({
    url: '/scm/sales/approve/' + salesId,
    method: 'put'
  })
}

export function rejectSales(salesId) {
  return request({
    url: '/scm/sales/reject/' + salesId,
    method: 'put'
  })
}

export function lockSales(salesId) {
  return request({
    url: '/scm/sales/lock/' + salesId,
    method: 'put'
  })
}

export function shipSales(data) {
  return request({
    url: '/scm/sales/ship',
    method: 'put',
    data: data
  })
}
