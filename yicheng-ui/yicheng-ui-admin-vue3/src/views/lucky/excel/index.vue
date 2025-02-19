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
          <span class="span">
            由【{{formData.createrusername}}】
          </span>
          <span class="span">
            于【{{ formatCreateTime }}】创建
          </span>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="24">
            <LuckySheet  @call-parent-method="parentMethod" @project-number-change="handleProjectNumberChange" v-model="formData.content" prop="content" :doc-title="formData.title"/>
        </el-col>
      </el-row>

    </el-form>

</template>

<script lang="ts" setup>
import { DocApi } from '@/api/system/doc'
import { useTagsViewStore } from '@/store/modules/tagsView'
import { useUserStore } from '@/store/modules/user'
import { onMounted, computed, ref } from 'vue'

const { t } = useI18n() // 国际化
const message = useMessage() // 消息
const { query } = useRoute() // 路由信息
const { push, currentRoute } = useRouter() // 路由
const { delView } = useTagsViewStore() // 视图操作
const userStore = useUserStore() // 添加这行

const formLoading = ref(false) // 表单的加载中：1）修改时的数据加载；2）提交的按钮禁用
const formData = ref<{
  id?: number
  createuserid?: number
  createrusername?: string
  createtime?: Date
  content?: string
  title?: string
}>({
  id: undefined,
  createuserid: undefined,
  createrusername: undefined,
  createtime: undefined,
  content: undefined,
  title: undefined,
})

// 获取数据
const getFormData = async () => {
  try {
    formLoading.value = true
    console.info(query.id) 
    const res = await DocApi.getDoc(Number(query.id))
    formData.value = res
    console.info(formData.value)
  } catch (error) {
    message.error('获取数据失败')
  } finally {
    formLoading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  if (query.id) {
    //修改文档
    getFormData()
  }else{
    //新增文档
    formData.value.createuserid = userStore.user.id
    formData.value.createrusername = userStore.user.nickname
    formData.value.createtime = new Date()
  }
})

// 添加计算属性来格式化时间
const formatCreateTime = computed(() => {
  if (!formData.value.createtime) return ''
  const date = new Date(formData.value.createtime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
})

// 新增一个可以被容器调用的方法
const parentMethod = () => {
  console.log('关闭本页面，返回列表页')
  delView(unref(currentRoute))
  push('/system/doc/index')//返回列表页后 想要刷新列表的话，取消菜单管理中的页面缓存即可
}

// 添加处理工程编号变化的方法
const handleProjectNumberChange = (value: string) => {
  console.log('工程编号发生变化:', value)
  // 这里可以添加你的业务逻辑
}

</script>

<style>
.span {
  margin-right: 0px;
  height: 24px;
  line-height: 24px;
  font-size: 14px;
  color: #606266;
}

</style>
