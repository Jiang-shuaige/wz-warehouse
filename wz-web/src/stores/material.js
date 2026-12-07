import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as materialApi from '@/api/material'

export const useMaterialStore = defineStore('material', () => {
  // state
  const list = ref([])
  const total = ref(0)
  const loading = ref(false)

  // actions
  async function fetchMaterials(params) {
    loading.value = true
    try {
      const res = await materialApi.listMaterials(params)
      const data = res.data || res
      list.value = Array.isArray(data) ? data : (data.records || data.list || data.rows || [])
      total.value = res.total || data.total || 0
    } finally {
      loading.value = false
    }
  }

  async function createMaterial(data) {
    const res = await materialApi.createMaterial(data)
    return res.data || res
  }

  async function updateMaterial(id, data) {
    const res = await materialApi.updateMaterial(id, data)
    return res.data || res
  }

  async function deleteMaterial(id) {
    await materialApi.deleteMaterial(id)
    await fetchMaterials()
  }

  async function getMaterialById(id) {
    const res = await materialApi.getMaterialById(id)
    return res.data || res
  }

  return {
    list,
    total,
    loading,
    fetchMaterials,
    createMaterial,
    updateMaterial,
    deleteMaterial,
    getMaterialById
  }
})
