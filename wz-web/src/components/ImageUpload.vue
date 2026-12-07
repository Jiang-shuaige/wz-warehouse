<template>
  <div class="image-upload">
    <el-upload
      ref="uploadRef"
      list-type="picture-card"
      :auto-upload="false"
      :show-file-list="false"
      :disabled="disabled"
      accept="image/*"
      :on-change="handleChange"
    >
      <template v-if="modelValue">
        <div class="image-preview">
          <img :src="modelValue" alt="preview" />
          <div class="image-overlay">
            <el-button
              type="danger"
              size="small"
              circle
              :disabled="disabled"
              @click.stop="handleRemove"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </template>
      <template v-else>
        <el-icon :size="32"><Plus /></el-icon>
        <div class="upload-text">点击或拖拽上传图片</div>
      </template>
    </el-upload>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Plus, Delete } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  disabled: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue'])

const uploadRef = ref(null)

function handleChange(uploadFile) {
  const file = uploadFile.raw
  if (!file) return

  const reader = new FileReader()
  reader.onload = (e) => {
    emit('update:modelValue', e.target.result)
  }
  reader.readAsDataURL(file)
}

function handleRemove() {
  emit('update:modelValue', '')
}
</script>

<style scoped>
.image-upload {
  display: inline-block;
}
.image-preview {
  position: relative;
  width: 100%;
  height: 100%;
}
.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.image-overlay {
  position: absolute;
  top: 4px;
  right: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}
.image-preview:hover .image-overlay {
  opacity: 1;
}
.upload-text {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
