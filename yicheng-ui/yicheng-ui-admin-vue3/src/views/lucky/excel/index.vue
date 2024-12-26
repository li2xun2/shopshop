<template>
  <el-form
      ref="formRef"
      :model="formData"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-row>
        <el-col :span="12">
          <el-form-item label="文档标题:" prop="title">
            <el-input v-model="formData.title" placeholder="请输入文档标题" />
          </el-form-item>
        </el-col>
        <el-col :span="12" style="text-align: right">
          <sapn class="span">
            创建人:{{formData.createrusername}}
          </sapn>
          <sapn class="span">
            创建时间:{{ formData.createtime }}
          </sapn>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="24">
            <LuckySheet v-model="formData.content" prop="content"/>
        </el-col>
      </el-row>

    </el-form>

</template>

<script lang="ts" setup>
//import { DocApi, DocVO } from '@/api/system/doc'
import { useTagsViewStore } from '@/store/modules/tagsView'

defineOptions({ name: 'DocFormEditor' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息
const { query } = useRoute() // 路由信息
const { delView } = useTagsViewStore() // 视图操作

const formLoading = ref(false) // 表单的加载中：1）修改时的数据加载；2）提交的按钮禁用
const formData = ref({
  id: undefined,
  createuserid: undefined,
  createrusername: undefined,
  createtime: undefined,
  content: undefined,
  title: undefined,
})

</script>

<style>
.span{
  margin-right: 10px;
  height:32px;
  line-height: 32px;
  color:#606266;
}

</style>
