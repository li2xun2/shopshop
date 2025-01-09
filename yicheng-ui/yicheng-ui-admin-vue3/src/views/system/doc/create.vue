<template>
  <el-form
      ref="formRef"
      :model="formData"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-row>
        <el-col :span="24">
            <LuckySheet
            ref="luckySheetRef" 
@call-parent-method="parentMethod"
            :doc-title="formData.title" :doc-id="formData.id" :process-key="formData.processKey" />
        </el-col>
      </el-row>

    </el-form>

</template>

<script lang="ts" setup>
import { DocApi } from '@/api/system/doc'
import { useTagsViewStore } from '@/store/modules/tagsView'
import { useUserStore } from '@/store/modules/user'
import { onMounted, computed, ref } from 'vue'

const luckySheetRef = ref(null)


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
  processKey?: string
  instanceid?: string
}>({
  id: undefined,
  createuserid: undefined,
  createrusername: undefined,
  createtime: undefined,
  content: undefined,
  title: undefined,
  instanceid: undefined,
  processKey: undefined
})

// 获取数据--编辑文档
const getFormData = async () => {
  try {
    formLoading.value = true
    var id = query.id
    //const res = await DocApi.getDoc(Number(id))//传业务id
    const res = await DocApi.getDoc(id as string)//传流程id
    formData.value = res
    formData.value.instanceid = id as string
    console.info(formData.value)

    loadLuckySheetData()
  } catch (error) {
    message.error('获取数据失败')
  } finally {
    formLoading.value = false
  }
}

const loadLuckySheetData = () => {
    console.info("编辑文档") 
    luckySheetRef.value.loadData('2',formData.value.instanceid,formData.value.content) // 调用 LuckySheet 的 loadData 方法
}

// 页面加载时获取数据
onMounted(() => {
  console.info("创建文档参数信息：")
  console.info(query)
  
  if (query.id) {
    //修改文档
    getFormData()
  }else{
    //新增文档
    formData.value.createuserid = userStore.user.id
    formData.value.createrusername = userStore.user.nickname
    formData.value.createtime = new Date()

    formData.value.processKey = query.processKey as string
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
  push('/my')//返回列表页后 想要刷新列表的话，取消菜单管理中的页面缓存即可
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
