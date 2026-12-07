import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as inboundApi from '@/api/inbound'
import { useMaterialStore } from '@/stores/material'

export const useInboundStore = defineStore('inbound', () => {
  // state
  const list = ref([])
  const total = ref(0)
  const loading = ref(false)

  // actions
  async function fetchRecords(params) {
    loading.value = true
    try {
      const res = await inboundApi.listRecords(params)
      const data = res.data || res
      list.value = Array.isArray(data) ? data : (data.records || data.list || data.rows || [])
      total.value = res.total || data.total || 0
    } finally {
      loading.value = false
    }
  }

  async function createRecord(data) {
    const res = await inboundApi.createRecord(data)
    // 入库后刷新物资库存数据
    const materialStore = useMaterialStore()
    await materialStore.fetchMaterials({ page: 1, pageSize: 999 })
    return res.data || res
  }

  return {
    list,
    total,
    loading,
    fetchRecords,
    createRecord
  }
})
