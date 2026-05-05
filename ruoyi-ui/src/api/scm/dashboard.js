import request from '@/utils/request'

export function getDashboard() {
  return request({
    url: '/scm/dashboard',
    method: 'get'
  })
}
