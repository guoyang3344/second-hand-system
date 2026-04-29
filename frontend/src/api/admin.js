import request from '@/utils/request'

export function adminLogin(data) {
  return request({
    url: '/admin/login',
    method: 'post',
    data
  })
}

export function getAdminInfo() {
  return request({
    url: '/admin/info',
    method: 'get'
  })
}

export function getUserList(params) {
  return request({
    url: '/admin/user/list',
    method: 'get',
    params
  })
}

export function updateUserStatus(userId, status) {
  return request({
    url: `/admin/user/status/${userId}`,
    method: 'put',
    params: { status }
  })
}

export function getAdminList(params) {
  return request({
    url: '/admin/list',
    method: 'get',
    params
  })
}

export function addAdmin(data) {
  return request({
    url: '/admin/add',
    method: 'post',
    data
  })
}

export function updateAdminStatus(adminId, status) {
  return request({
    url: `/admin/status/${adminId}`,
    method: 'put',
    params: { status }
  })
}

export function deleteAdmin(adminId) {
  return request({
    url: `/admin/${adminId}`,
    method: 'delete'
  })
}
