import request from '@/utils/request'

export function listPurchase(query) {
  return request({
    url: '/scm/purchase/list',
    method: 'get',
    params: query
  })
}

export function getPurchase(purchaseId) {
  return request({
    url: '/scm/purchase/' + purchaseId,
    method: 'get'
  })
}

export function addPurchase(data) {
  return request({
    url: '/scm/purchase',
    method: 'post',
    data: data
  })
}

export function updatePurchase(data) {
  return request({
    url: '/scm/purchase',
    method: 'put',
    data: data
  })
}

export function delPurchase(purchaseId) {
  return request({
    url: '/scm/purchase/' + purchaseId,
    method: 'delete'
  })
}

export function submitPurchase(purchaseId) {
  return request({
    url: '/scm/purchase/submit/' + purchaseId,
    method: 'put'
  })
}

export function approvePurchase(purchaseId) {
  return request({
    url: '/scm/purchase/approve/' + purchaseId,
    method: 'put'
  })
}

export function rejectPurchase(purchaseId) {
  return request({
    url: '/scm/purchase/reject/' + purchaseId,
    method: 'put'
  })
}

export function receivePurchase(data) {
  return request({
    url: '/scm/purchase/receive',
    method: 'put',
    data: data
  })
}

export function inspectPurchase(data) {
  return request({
    url: '/scm/purchase/inspect',
    method: 'put',
    data: data
  })
}
