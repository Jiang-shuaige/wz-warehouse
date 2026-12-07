import request from './request'

export function listMaterials(params) {
  return request({
    url: '/api/materials',
    method: 'get',
    params
  })
}

export function getMaterialById(id) {
  return request({
    url: `/api/materials/${id}`,
    method: 'get'
  })
}

export function getMaterialByCode(code) {
  return request({
    url: `/api/materials/code/${code}`,
    method: 'get'
  })
}

export function createMaterial(data) {
  return request({
    url: '/api/materials',
    method: 'post',
    data
  })
}

export function updateMaterial(id, data) {
  return request({
    url: `/api/materials/${id}`,
    method: 'put',
    data
  })
}

export function deleteMaterial(id) {
  return request({
    url: `/api/materials/${id}`,
    method: 'delete'
  })
}
