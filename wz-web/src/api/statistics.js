import request from './request'

export function getDashboard() {
  return request({
    url: '/api/statistics/dashboard',
    method: 'get'
  })
}

export function getCategory() {
  return request({
    url: '/api/statistics/category',
    method: 'get'
  })
}

export function getMonthlyTrend(months = 12) {
  return request({
    url: '/api/statistics/monthly-trend',
    method: 'get',
    params: { months }
  })
}

export function getDailyTrend(days = 7) {
  return request({
    url: '/api/statistics/daily-trend',
    method: 'get',
    params: { days }
  })
}

export function getTopFlow(limit = 10) {
  return request({
    url: '/api/statistics/top-flow',
    method: 'get',
    params: { limit }
  })
}
