<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" :fullscreen="true" width="100%" top="0">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-row>
        <el-col :span="12">
          <el-form-item label="文档标题" prop="title">
            <el-input v-model="formData.title" placeholder="请输入文档标题" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="创建人" prop="createrusername">
            <el-input v-model="formData.createrusername" placeholder="请输入创建人名称" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="创建时间" prop="createtime">
            <el-date-picker
              v-model="formData.createtime"
              type="date"
              value-format="x"
              placeholder="选择创建时间"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="24">
          <el-form-item label="文档内容" prop="content">
            <LuckySheet v-model="formData.content" />
          </el-form-item>
        </el-col>
      </el-row>

    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import { DocApi, DocVO } from '@/api/system/doc'

/** 在线文档 表单 */
defineOptions({ name: 'DocForm' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 表单的加载中：1）修改时的数据加载；2）提交的按钮禁用
const formType = ref('') // 表单的类型：create - 新增；update - 修改
const formData = ref({
  id: undefined,
  createuserid: undefined,
  createrusername: undefined,
  createtime: undefined,
  content: undefined,
  title: undefined,
})
const formRules = reactive({
  createuserid: [{ required: true, message: '创建人ID不能为空', trigger: 'blur' }],
  createrusername: [{ required: true, message: '创建人名称不能为空', trigger: 'blur' }],
  createtime: [{ required: true, message: '创建时间不能为空', trigger: 'blur' }],
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
})
const formRef = ref() // 表单 Ref

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      formData.value = await DocApi.getDoc(id)
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/** 提交表单 */
const emit = defineEmits(['success']) // 定义 success 事件，用于操作成功后的回调
const submitForm = async () => {
  // 校验表单
  await formRef.value.validate()
  // 提交请求
  formLoading.value = true
  try {
    const data = formData.value as unknown as DocVO
    if (formType.value === 'create') {
      await DocApi.createDoc(data)
      message.success(t('common.createSuccess'))
    } else {
      await DocApi.updateDoc(data)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    // 发送操作成功的事件
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  formData.value = {
    id: undefined,
    createuserid: undefined,
    createrusername: undefined,
    createtime: undefined,
    content: undefined,
    title: undefined,
  }
  formRef.value?.resetFields()
}
</script>