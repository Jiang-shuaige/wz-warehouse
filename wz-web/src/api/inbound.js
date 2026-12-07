import request from './request'

export function listRecords(params) {
  return request({
    url: '/api/inbound-records',
    method: 'get',
    params
  })
}

export function getRecord(id) {
  return request({
    url: `/api/inbound-records/${id}`,
    method: 'get'
  })
}

export function createRecord(data) {
  return request({
    url: '/api/inbound-records',
    method: 'post',
    data
  })
}
