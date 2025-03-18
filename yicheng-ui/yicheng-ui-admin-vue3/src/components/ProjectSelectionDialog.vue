<template>
  <Teleport to="body">
    <div
v-if="visible" 
         ref="dialogRef"
         class="project-selection-dialog"
         :style="dialogStyle">
      <div class="dialog-header">
        <span class="dialog-title">请选择工程编号</span>
        <span class="dialog-close" @click="close">✕</span>
      </div>
      <ul class="project-list">
        <li
v-for="item in projectList" 
            :key="item"
            class="project-item"
            @click="handleSelect(item)"
            @mouseover="hoveredItem = item"
            @mouseout="hoveredItem = null"
            :class="{ 'hover': hoveredItem === item }">
          {{ item }}
        </li>
      </ul>
    </div>
  </Teleport>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const props = defineProps({
  visible: Boolean,
  projectList: {
    type: Array,
    default: () => []
  },
  cellInfo: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:visible', 'select'])

const dialogRef = ref(null)
const hoveredItem = ref(null)

// 简化为固定在屏幕中央
const dialogStyle = computed(() => ({
  left: '50%',
  top: '50%',
  transform: 'translate(-50%, -50%)'
}))

// 处理选择
const handleSelect = (item) => {
  emit('select', item)
  close()
}

// 关闭对话框
const close = () => {
  emit('update:visible', false)
}
</script>

<style scoped>
.project-selection-dialog {
  position: fixed;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 10px;
  z-index: 10000;
  width: 300px;
  max-height: 400px;
  overflow-y: auto;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

.dialog-title {
  font-weight: bold;
}

.dialog-close {
  cursor: pointer;
  color: #909399;
}

.project-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.project-item {
  cursor: pointer;
  padding: 8px 12px;
  transition: all 0.3s;
  border-radius: 4px;
}

.project-item.hover {
  background-color: #f5f7fa;
}
</style> 