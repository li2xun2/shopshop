<template>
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

</template>

<script lang="ts" setup>
import { DocApi, DocVO } from '@/api/system/doc'
import { useTagsViewStore } from '@/store/modules/tagsView'
import { useFormCreateDesigner } from '@/components/FormCreate'

defineOptions({ name: 'DocFormEditor' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息
const { query } = useRoute() // 路由信息
const { delView } = useTagsViewStore() // 视图操作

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

</script>
