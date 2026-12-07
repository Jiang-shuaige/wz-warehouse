import request from './request'

export function listRecords(params) {
  return request({
    url: '/api/outbound-records',
    method: 'get',
    params
  })
}

export function getRecord(id) {
  return request({
    url: `/api/outbound-records/${id}`,
    method: 'get'
  })
}

export function createRecord(data) {
  return request({
    url: '/api/outbound-records',
    method: 'post',
    data
  })
}
