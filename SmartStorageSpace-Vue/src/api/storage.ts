import request from './index'
import type { StorageGrid, GridQueryParams, GridPrice, GridStatus } from '@/types/storage'

export function getGridList(params?: GridQueryParams) {
  return request<{ list: StorageGrid[]; total: number }>({
    url: '/storage-grids',
    method: 'GET',
    params
  })
}

export function getGridDetail(gridId: number) {
  return request<{ grid: StorageGrid }>({
    url: `/storage-grids/${gridId}`,
    method: 'GET'
  })
}

export function getGridPrices() {
  return request<{ prices: GridPrice[] }>({
    url: '/storage-grids/prices',
    method: 'GET'
  })
}

export function getMyGrid() {
  return request<{ grid: StorageGrid | null }>({
    url: '/storage-grids/my',
    method: 'GET'
  })
}

export function getGridStatus(gridId: number) {
  return request<{ status: GridStatus }>({
    url: `/storage-grids/${gridId}/status`,
    method: 'GET'
  })
}

export function getAllGridStatus() {
  return request<StorageGrid[]>({
    url: '/storage-grids/all',
    method: 'GET'
  })
}

export function releaseGrid(gridId: number) {
  return request({
    url: `/storage-grids/${gridId}/release`,
    method: 'POST'
  })
}

export function updateGridStatus(gridId: number, status: number) {
  return request({
    url: `/storage-grids/${gridId}/status`,
    method: 'PUT',
    params: { status }
  })
}

export function createGrid(gridData: Partial<StorageGrid>) {
  return request({
    url: '/admin/storage-grids',
    method: 'POST',
    data: gridData
  })
}

export function deleteGrid(gridId: number) {
  return request({
    url: `/admin/storage-grids/${gridId}`,
    method: 'DELETE'
  })
}

export function updateGrid(gridId: number, gridData: Partial<StorageGrid>) {
  return request({
    url: `/admin/storage-grids/${gridId}`,
    method: 'PUT',
    data: gridData
  })
}
