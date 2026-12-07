import request from './request'

export function getUsers(params) {
  return request({
    url: '/api/users',
    method: 'get',
    params
  })
}

export function getUser(id) {
  return request({
    url: `/api/users/${id}`,
    method: 'get'
  })
}

export function createUser(data) {
  return request({
    url: '/api/users',
    method: 'post',
    data
  })
}

export function updateUser(id, data) {
  return request({
    url: `/api/users/${id}`,
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/api/users/${id}`,
    method: 'delete'
  })
}
