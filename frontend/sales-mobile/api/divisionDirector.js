import { request } from '../utils/request'

export function fetchDivisionDirectorDashboard() {
  return request({
    url: '/api/v1/division-director/h5-dashboard'
  })
}

export function fetchDivisionOfficeRanking() {
  return request({
    url: '/api/v1/division-director/office-ranking'
  })
}

export function fetchDivisionCurrentProfile() {
  return request({
    url: '/api/v1/mobile/division/current-profile'
  })
}

export function fetchDivisionDataScope() {
  return request({
    url: '/api/v1/mobile/division/data-scope'
  })
}

export function fetchDivisionEntryConfig() {
  return request({
    url: '/api/v1/mobile/division/entry-config',
    header: {
      'X-Entry-Type': 'H5'
    }
  })
}

export function fetchDivisionOffices() {
  return request({
    url: '/api/v1/mobile/division/offices'
  })
}

export function fetchDivisionManagers(params = {}) {
  return request({
    url: '/api/v1/mobile/division/managers',
    data: params
  })
}

export function fetchDivisionSalesDirectors(params = {}) {
  return request({
    url: '/api/v1/mobile/division/sales-directors',
    data: params
  })
}

export function fetchDivisionDailyReports(params = {}) {
  return request({
    url: '/api/v1/mobile/division/daily-reports',
    data: params
  })
}

export function fetchDivisionWeeklyReports(params = {}) {
  return request({
    url: '/api/v1/mobile/division/weekly-reports',
    data: params
  })
}
