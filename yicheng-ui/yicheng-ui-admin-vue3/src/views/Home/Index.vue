<template>
  <div>
    <el-card shadow="never">
      <el-skeleton :loading="loading" animated>
        <el-row :gutter="16" justify="space-between">
          <el-col :xl="12" :lg="12" :md="12" :sm="24" :xs="24">
            <div class="flex items-center">
              <el-avatar :src="avatar" :size="70" class="mr-16px">
                <img src="@/assets/imgs/avatar.gif" alt="" />
              </el-avatar>
              <div>
                <div class="text-20px">
                  {{ t('workplace.welcome') }} {{ username }} {{ t('workplace.happyDay') }}
                </div>
                <div class="mt-10px text-14px text-gray-500">
                  <div>{{ currentDate }} {{ currentWeekday }} {{ lunarDate }}</div>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :xl="12" :lg="12" :md="12" :sm="24" :xs="24">
            <div class="h-70px flex items-center justify-end lt-sm:mt-10px">

              <div v-if="false" class="px-8px text-right">
                <div class="mb-16px text-14px text-gray-400">{{ t('workplace.project') }}</div>
                <CountTo
                  class="text-20px"
                  :start-val="0"
                  :end-val="totalSate.project"
                  :duration="2600"
                />
              </div>

              <el-divider direction="vertical" />
              <div class="px-8px text-right">
                <div class="mb-16px text-14px text-gray-400">待办</div>
                <CountTo
                  class="text-20px"
                  :class="{ 'text-red-500 cursor-pointer': totalSate.todo > 0 }"
                  :start-val="0"
                  :end-val="totalSate.todo"
                  :duration="2600"
                  @click="totalSate.todo > 0 ? $router.push('/task/todo') : null"
                />
              </div>
              <el-divider direction="vertical" border-style="dashed" />
              <div v-if="false"  class="px-8px text-right">
                <div class="mb-16px text-14px text-gray-400">{{ t('workplace.access') }}</div>
                <CountTo
                  class="text-20px"
                  :start-val="0"
                  :end-val="totalSate.access"
                  :duration="2600"
                />
              </div>
            </div>
          </el-col>
        </el-row>
      </el-skeleton>
    </el-card>
  </div>

  <el-row class="mt-8px" :gutter="8" justify="space-between">
    <el-col :xl="16" :lg="16" :md="24" :sm="24" :xs="24" class="mb-8px">
      <el-card shadow="never">
        <template #header>
          <div class="h-3 flex justify-between">
            <span>悟诚自研产品</span>
            <el-link
              type="primary"
              :underline="false"
              href="https://github.com/yichengcode"
              target="_blank"
            >
              {{ t('action.more') }}
            </el-link>
          </div>
        </template>
        <el-skeleton :loading="loading" animated>
          <el-row>
            <el-col
              v-for="(item, index) in projects"
              :key="`card-${index}`"
              :xl="8"
              :lg="8"
              :md="8"
              :sm="24"
              :xs="24"
            >
              <el-card shadow="hover" class="mr-5px mt-5px">
                <div class="flex items-center">
                  <Icon :icon="item.icon" :size="25" class="mr-8px" />
                  <span class="text-16px">{{ item.name }}</span>
                </div>
                <div class="mt-12px text-9px text-gray-400">{{ t(item.message) }}</div>
                <div class="mt-12px flex justify-between text-12px text-gray-400">
                  <span>{{ item.personal }}</span>
                  <span>{{ formatTime(item.time, 'yyyy-MM-dd') }}</span>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-skeleton>
      </el-card>

      <el-card shadow="never" class="mt-8px">
        <el-skeleton :loading="loading" animated>
          <el-row :gutter="20" justify="space-between">
            <el-col :xl="10" :lg="10" :md="24" :sm="24" :xs="24">
              <el-card shadow="hover" class="mb-8px">
                <el-skeleton :loading="loading" animated>
                  <Echart :options="pieOptionsData" :height="280" />
                </el-skeleton>
              </el-card>
            </el-col>
            <el-col :xl="14" :lg="14" :md="24" :sm="24" :xs="24">
              <el-card shadow="hover" class="mb-8px">
                <el-skeleton :loading="loading" animated>
                  <Echart :options="barOptionsData" :height="280" />
                </el-skeleton>
              </el-card>
            </el-col>
          </el-row>
        </el-skeleton>
      </el-card>

    </el-col>
    <el-col :xl="8" :lg="8" :md="24" :sm="24" :xs="24" class="mb-8px">
      <el-card shadow="never">
        <template #header>
          <div class="h-3 flex justify-between">
            <span>{{ t('workplace.shortcutOperation') }}</span>
          </div>
        </template>
        <el-skeleton :loading="loading" animated>
          <el-row>
            <el-col v-for="item in shortcut" :key="`team-${item.name}`" :span="8" class="mb-8px">
              <div class="flex items-center">
                <Icon :icon="item.icon" class="mr-8px" />
                <el-link type="default" :underline="false" :href="`${item.url}`" target="_blank">
                  {{ item.name }}
                </el-link>
              </div>
            </el-col>
          </el-row>
        </el-skeleton>
      </el-card>
      <el-card shadow="never" class="mt-8px">
        <template #header>
          <div class="h-3 flex justify-between">
            <span>{{ t('workplace.notice') }}</span>
            <el-link type="primary" :underline="false">{{ t('action.more') }}</el-link>
          </div>
        </template>
        <el-skeleton :loading="loading" animated>
          <div v-for="(item, index) in notice" :key="`dynamics-${index}`">
            <div class="flex items-center">
              <el-avatar :src="avatar" :size="35" class="mr-16px">
                <img src="@/assets/imgs/avatar.gif" alt="" />
              </el-avatar>
              <div>
                <div class="text-14px">
                  <Highlight :keys="item.keys.map((v) => t(v))">
                    {{ item.type }} : {{ item.title }}
                  </Highlight>
                </div>
                <div class="mt-16px text-12px text-gray-400">
                  {{ formatTime(item.date, 'yyyy-MM-dd') }}
                </div>
              </div>
            </div>
            <el-divider />
          </div>
        </el-skeleton>
      </el-card>
    </el-col>
  </el-row>
</template>
<script lang="ts" setup>
import { set } from 'lodash-es'
import { EChartsOption } from 'echarts'
import { formatTime } from '@/utils'
import { ref } from 'vue'

import { useUserStore } from '@/store/modules/user'
import { useWatermark } from '@/hooks/web/useWatermark'
import type { WorkplaceTotal, Project, Notice, Shortcut } from './types'
import { pieOptions, barOptions } from './echarts-data'

import * as TaskApi from '@/api/bpm/task'

import { getLunar } from "chinese-lunar-calendar";

defineOptions({ name: 'Home' })

const { t } = useI18n()
const userStore = useUserStore()
const { setWatermark } = useWatermark()
const loading = ref(true)
const avatar = userStore.getUser.avatar
const username = userStore.getUser.nickname
const pieOptionsData = reactive<EChartsOption>(pieOptions) as EChartsOption
// 获取统计数
let totalSate = reactive<WorkplaceTotal>({
  project: 0,
  access: 0,
  todo: 0
})

const getCount = async () => {
  const data = {
    project: 40,
    access: 2340,
    todo: 10
  }

  const queryTodoParams = reactive({
    pageNo: 1,
    pageSize: 10,
    name: '',
    category: undefined,
    createTime: []
  })

  const toDodata = await TaskApi.getTaskTodoPage(queryTodoParams)
  data.todo = toDodata.total
  
  totalSate = Object.assign(totalSate, data)
}

// 获取项目数
let projects = reactive<Project[]>([])
const getProject = async () => {
  const data = [
    {
      name: 'MES',
      icon: 'akar-icons:github-fill',
      message: '车间管理、生产管理、质量管理、条码管理、设备管理、成本管理、绩效管理（报工）、报表分析',
      personal: '轻量化车间管理',
      time: new Date()
    },
    {
      name: '易程低代码平台',
      icon: 'logos:vue',
      message: '后台管理、移动端管理、数据大屏、报表分析、BPM工作流、系统集成底座',
      personal: '低代码开发平台',
      time: new Date()
    },
    {
      name: 'PMO系统',
      icon: 'logos:vue',
      message: '项目管理、项目进度、项目成本、项目风险、项目质量、项目文档、绩效考评',
      personal: '项目管理系统',
      time: new Date()
    },
    {
      name: '会计档案&电子票夹',
      icon: 'logos:vue',
      message: '一键归档、电子档案、档案管理、档案查询、档案借阅、电子票夹',
      personal: '会计领域的档案管理平台',
      time: new Date()
    },
    {
      name: '报表及大屏',
      icon: 'akar-icons:github',
      message: '数据大屏、报表分析、数据可视化',
      personal: '数据分析平台',
      time: new Date()
    },
    {
      name: 'AI智库',
      icon: 'logos:vue',
      message: '企业级知识管理、AI问答',
      personal: '企业级知识管理平台',
      time: new Date()
    }
    
  ]
  projects = Object.assign(projects, data)
}

// 获取通知公告
let notice = reactive<Notice[]>([])
const getNotice = async () => {
  const data = [
    {
      title: '系统支持 JDK 8/17/21，Vue 2/3',
      type: '通知',
      keys: ['通知', '8', '17', '21', '2', '3'],
      date: new Date()
    },
    {
      title: '后端提供 Spring Boot 2.7/3.2 + Cloud 双架构',
      type: '公告',
      keys: ['公告', 'Boot', 'Cloud'],
      date: new Date()
    }
  ]
  notice = Object.assign(notice, data)
}

// 获取快捷入口
let shortcut = reactive<Shortcut[]>([])

const getShortcut = async () => {
  const data = [
    {
      name: 'PMO系统',
      icon: 'akar-icons:github-fill',
      url: 'http://pmo.ngrok.wucheer.com.cn/'
    },
    {
      name: '增宇CRM',
      icon: 'logos:vue',
      url: 'http://bdawbt001.gnway.org:8000/'
    },
    {
      name: '电子票夹',
      icon: 'vscode-icons:file-type-vite',
      url: 'http://invoice.ngrok.wucheer.com.cn/'
    },
    {
      name: '悟诚知识库',
      icon: 'logos:angular-icon',
      url: 'http://zsk.ngrok.wucheer.com.cn/'
    },
    {
      name: '用友IKM',
      icon: 'logos:react',
      url: 'https://ikm.yonyou.com/'
    },
    {
      name: 'TAPD',
      icon: 'logos:webpack',
      url: 'https://www.tapd.cn/'
    }
  ]
  shortcut = Object.assign(shortcut, data)
}

// 用户来源
const getUserAccessSource = async () => {
  const data = [
    { value: 335, name: 'analysis.directAccess' },
    { value: 310, name: 'analysis.mailMarketing' },
    { value: 234, name: 'analysis.allianceAdvertising' },
    { value: 135, name: 'analysis.videoAdvertising' },
    { value: 1548, name: 'analysis.searchEngines' }
  ]
  set(
    pieOptionsData,
    'legend.data',
    data.map((v) => t(v.name))
  )
  pieOptionsData!.series![0].data = data.map((v) => {
    return {
      name: t(v.name),
      value: v.value
    }
  })
}
const barOptionsData = reactive<EChartsOption>(barOptions) as EChartsOption

// 周活跃量
const getWeeklyUserActivity = async () => {
  const data = [
    { value: 13253, name: 'analysis.monday' },
    { value: 34235, name: 'analysis.tuesday' },
    { value: 26321, name: 'analysis.wednesday' },
    { value: 12340, name: 'analysis.thursday' },
    { value: 24643, name: 'analysis.friday' },
    { value: 1322, name: 'analysis.saturday' },
    { value: 1324, name: 'analysis.sunday' }
  ]
  set(
    barOptionsData,
    'xAxis.data',
    data.map((v) => t(v.name))
  )
  set(barOptionsData, 'series', [
    {
      name: t('analysis.activeQuantity'),
      data: data.map((v) => v.value),
      type: 'bar'
    }
  ])
}

const getAllApi = async () => {
  await Promise.all([
    getCount(),
    getProject(),
    getNotice(),
    getShortcut(),
    getUserAccessSource(),
    getWeeklyUserActivity()
  ])
  loading.value = false
}

getAllApi()

const currentDate = ref('')
const currentWeekday = ref('')
const lunarDate = ref('')

// 计算当前日期、星期和阴历日期
const updateDateInfo = () => {
  const now = new Date()
  currentDate.value = now.toLocaleDateString() // 获取当前日期
  currentWeekday.value = now.toLocaleString('zh-CN', { weekday: 'long' }) // 获取当前星期
  lunarDate.value = getLunarDate(now) // 获取阴历日期
}

// 获取阴历日期的函数（示例，具体实现可能需要根据实际需求调整）
const getLunarDate = (date) => {
  // 初始化日历
  const curYear = date.getFullYear(); // 当前年份
  const curMonth = date.getMonth() + 1; // 当前月份
  const curDay = date.getDate(); // 当前日期
 
  const lunarDate1 = getLunar(curYear, curMonth, curDay);
  return lunarDate1.lunarYear +'（'+lunarDate1.zodiac+'年）'+ lunarDate1.dateStr;
}
// 在组件加载时更新日期信息
updateDateInfo()
</script>
