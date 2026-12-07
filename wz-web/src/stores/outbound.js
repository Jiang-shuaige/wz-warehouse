import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as outboundApi from '@/api/outbound'
import { useMaterialStore } from '@/stores/material'

export const useOutboundStore = defineStore('outbound', () => {
  // state
  const list = ref([])
  const total = ref(0)
  const loading = ref(false)

  // actions
  async function fetchRecords(params) {
    loading.value = true
    try {
      const res = await outboundApi.listRecords(params)
      const data = res.data || res
      list.value = Array.isArray(data) ? data : (data.records || data.list || data.rows || [])
      total.value = res.total || data.total || 0
    } finally {
      loading.value = false
    }
  }

  async function createRecord(data) {
    try {
      const res = await outboundApi.createRecord(data)
      // 出库后刷新物资库存数据
      const materialStore = useMaterialStore()
      await materialStore.fetchMaterials({ page: 1, pageSize: 999 })
      return res.data || res
    } catch (err) {
      // 处理库存不足等业务错误
      const msg = err?.response?.data?.message || err?.message || '出库操作失败'
      throw new Error(msg)
    }
  }

  return {
    list,
    total,
    loading,
    fetchRecords,
    createRecord
  }
})
