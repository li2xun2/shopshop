<template>
  <div
v-if="fromPage=='1' || fromPage == '2'" 
  style="top: 0; margin-bottom:10px; display: flex; justify-content: space-between; align-items: center">
    <div>
       <!-- 添加日期选择器 -->
       <div style="display: inline-block; margin-left: 20px;">
        <el-date-picker
          v-model="startDate"
          type="date"
          placeholder="开始日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 150px;"
        />
        <span style="margin: 0 10px;">至</span>
        <el-date-picker
          v-model="endDate"
          type="date"
          placeholder="结束日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 150px;"
        />

      
        <el-button 
          type="primary" 
          @click="generateSchedule" 
          :loading="isGenerating"
          :disabled="!startDate || !endDate"
          style="margin-left: 10px;"
        >
          {{ isGenerating ? '生成中...' : '生成排期' }}
        </el-button>
    </div>
      <el-button 
        class="custom-button" 
        @click="triggerUpload"
      >
        本地上传EXCEL
      </el-button>
      <input 
        ref="fileInput"
        type="file" 
        @change="loadExcel" 
        accept=".xlsx" 
        style="display: none;"
      />

      <el-select 
        v-model="selected" 
        @change="selectExcel" 
        placeholder="从模版导入"
        style="margin-left: 10px; width: 160px;"
      >
        <el-option 
          v-for="option in options" 
          :key="option.value" 
          :label="option.text" 
          :value="option.value" 
        />
      </el-select>

     
    </div>
    <div class="button-group">
    
      <el-button 
        class="custom-button"
        @click="saveDocAndClose"
      >
        保存
      </el-button>
      <el-button 
        type="primary"
        @click="submmitDocAndClose"
      >
        保存并提交
      </el-button>
    </div>
  </div>
  <div class="luckysheet-container" :class="{ 'is-fullscreen': isFullscreen }">
    <div class="toolbar">
      <el-button 
  @click="toggleFullscreen"
  class="fullscreen-btn"
  :class="{ 'is-fullscreen': isFullscreen }"
  type="default"
  text
>
  <el-icon size="20px">
    <FullScreen v-if="!isFullscreen" />
    <svg v-else xmlns="http://www.w3.org/2000/svg" width="0.8em" height="1em" viewBox="0 0 304 384">
      <path fill="currentColor" d="M43 235v64h64v42H0V235zM0 149V43h107v42H43v64zm256 150v-64h43v106H192v-42zM192 43h107v106h-43V85h-64z" />
    </svg>
  </el-icon>
</el-button>


<el-button 
        class="update-storage-btn"
        @click="downloadExcel"
        type="primary"
        :loading="updating"
            size="small"
      >
        导出
      </el-button>

      <!-- 添加更新入库日期按钮 -->
      <el-button
        @click="updateStorageDates"
        class="update-storage-btn"
        type="primary"
        :loading="updating"
        size="small"
      >
        更新入库日期
      </el-button>

      <!-- 添加合计台数按钮 -->
      <el-button
        @click="calculateTotalQuantity"
        class="calculate-total-btn"
        type="primary"
        :loading="calculating"
        size="small"
      >
        合计
      </el-button>
    </div>

    <div 
      id="luckysheet" 
      ref="luckysheetRef"
    ></div>
  </div>
  <div v-if="isGenerating || isMaskShow" class="loading-mask">
    <el-icon class="loading-icon"><Loading /></el-icon>
    <span class="loading-text">{{ isGenerating ? '正在生成排期...' : '处理中...' }}</span>
  </div>

  <!-- 添加 Dialog 组件 -->
  <el-dialog
    v-model="dialogVisible"
    title="生产计划详情"
    width="1200px"
    :close-on-click-modal="false"
    class="custom-dialog"
    destroy-on-close
  >
    <!-- 添加顶部操作栏 -->
    <div class="dialog-header">
      <el-button 
        type="primary" 
        @click="exportToExcel"
        :loading="exporting"
      >
        <el-icon class="mr-1"><Download /></el-icon>
        导出Excel
      </el-button>
    </div>

    <el-table 
      v-loading="dialogLoading"
      :data="tableData" 
      style="width: 100%; margin-top: 16px;" 
      max-height="600"
      :header-cell-style="{
        background: '#f5f7fa',
        color: '#606266',
        fontWeight: 600,
        fontSize: '14px',
        padding: '12px 0'
      }"
      :cell-style="{
        padding: '12px 0',
        fontSize: '14px'
      }"
      border
      stripe
      highlight-current-row
    >
    <el-table-column 
        prop="spec" 
        label="工程编号" 
        min-width="200" 
        show-overflow-tooltip
        align="center"
      >
        <template #default="{ row }">
          <el-tooltip 
            :content="row.projectNumber" 
            placement="top" 
            :show-after="500"
            effect="dark"
          >
            <div class="ellipsis-cell">{{ row.projectNumber }}</div>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column 
        prop="spec" 
        label="规格" 
        min-width="250" 
        show-overflow-tooltip
        align="center"
      >
        <template #default="{ row }">
          <el-tooltip 
            :content="row.spec" 
            placement="top" 
            :show-after="500"
            effect="dark"
          >
            <div class="ellipsis-cell">{{ row.spec }}</div>
          </el-tooltip>
        </template>
      </el-table-column>

      <el-table-column 
        prop="material" 
        label="物料" 
        min-width="250" 
        show-overflow-tooltip
        align="center"
      >
        <template #default="{ row }">
          <el-tooltip 
            :content="row.material" 
            placement="top" 
            :show-after="500"
            effect="dark"
          >
            <div class="ellipsis-cell">{{ row.material }}</div>
          </el-tooltip>
        </template>
      </el-table-column>

      <el-table-column 
        prop="purchaseDate" 
        label="需求日期" 
        min-width="200"
        align="center"
      />
      
      <el-table-column 
        prop="requireDate" 
        label="使用日期" 
        min-width="200"
        align="center"
      />
    </el-table>
    <template #footer>
      <div class="dialog-footer">
        <el-button 
          @click="dialogVisible = false"
          plain
          :style="{ marginRight: '12px' }"
        >
          取 消
        </el-button>
        <el-button 
          type="primary" 
          @click="handleConfirm"
        >
          确 定
        </el-button>
      </div>
    </template>
  </el-dialog>

 
</template>

<script setup>
import { ref, onMounted, defineProps,defineEmits, toRefs } from 'vue'
import { Loading, Download, FullScreen, Close, Rank } from '@element-plus/icons-vue'
import { exportExcel } from './export'
import LuckyExcel from 'luckyexcel'
import { DocApi } from '@/api/system/doc'
import { useTagsViewStore } from '@/store/modules/tagsView'
import { WaterCoolingProgramApi } from '@/api/bpm/WaterCoolingProgram/WaterCoolingProgram'

import {getProcurementPlansBySpecs} from '@/api/bpm/ProcurementPlans/ProcurementPlans'

import { useUserStore } from '@/store/modules/user'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import * as XLSX from 'xlsx'
import ProjectSelectionDialog from '../ProjectSelectionDialog.vue'

const props = defineProps({
  docId: {
    type: String,
    default: ''
  },
  docTitle: {
    type: String,
    default: ''
  },
  docContent: {
    type: String,
    default: ''
  },
  processKey: {
    type: String,
    default: ''
  }
})

const { push, currentRoute } = useRouter() // 路由
const { delView } = useTagsViewStore() // 视图操作

const emit = defineEmits(['callParentMethod', 'project-number-change'])

const docInstanceid = ref('123')

const fromPage = ref('1')//1-创建文档，2-编辑文档，3-查看文档 1

const isMaskShow = ref(false)
const selected = ref('')
const jsonData = ref({})
const options = ref([
  {
    text: '水冷计划.xlsx',
    value: '/lucksheet/excel/shuilengjihua.xlsx',
  },
  { text: '测试'
    , value: '/lucksheet/excel/demo.xlsx',
  },
  { text: '检验记录'
  	, value: '/lucksheet/excel/jianyanjilu.xlsx',
  },
  {
    text: '风冷计划.xlsx',
    value: 'http://www.wucheer.com.cn/luckysheet/templetes/fenglengjihua.xlsx'
  },
  {
    text: '活动经费清单.xlsx',
    value: 'http://www.wucheer.com.cn/luckysheet/templetes/Activity%20costs%20tracker.xlsx'
  },
  {
    text: '任务计划.xlsx',
    value: 'http://www.wucheer.com.cn/luckysheet/templetes/Student%20assignment%20planner.xlsx'
  },
  { text: '时间表.xlsx', value: 'http://www.wucheer.com.cn/luckysheet/templetes/Blue%20timesheet.xlsx' },
  {
    text: '工作计划.xlsx',
    value: 'http://www.wucheer.com.cn/luckysheet/templetes/Student%20calendar%20%28Mon%29.xlsx'
  },
  {
    text: '进度及费用.xlsx',
    value: 'http://www.wucheer.com.cn/luckysheet/templetes/Blue%20mileage%20and%20expense%20report.xlsx'
  }
])

const startDate = ref('')
const endDate = ref('')
const dateFormat = ref('full')
const workdaysOnly = ref(false)

const dateFormatOptions = [
  { label: '日期', value: 'full' },
  { label: '月/日', value: 'short' },
  { label: 'yyyy-mm-dd', value: 'yyyy-mm-dd' }
]

// 添加状态变量
const isGenerating = ref(false)
const generateProgress = ref(0)
const fileInput = ref(null)

// 添加加载状态
const isLoading = ref(false)

// 添加响应式变量
const dialogVisible = ref(false)
const tableData = ref([])
const dialogLoading = ref(false)
const exporting = ref(false)

// 添加全屏相关
const isFullscreen = ref(false)
const luckysheetRef = ref(null)

const updating = ref(false)

const calculating = ref(false)

const projectList = ref([])
const cellInfo = ref(null)

const userStore = useUserStore()

// 日期信息对象结构包含：日期、月份、年份、是否月初、月份标题

// 添加一个变量来记录已处理的工程编号
let processedProjectNumbers = new Map(); // 记录每个单元格位置的已处理值

// 添加一个处理标记
const processedCells = new Map();

// 添加一个标记变量
let isDialogOpen = false;

// 触发文件上传
const triggerUpload = () => {
  fileInput.value.click()
}

// 修改查找日期行的函数
const findDateHeaderRow = () => {
  const sheet = window.luckysheet.getSheetData();
  if (!sheet) return -1;
  
  // 获取当前sheet的配置信息
  const config = window.luckysheet.getConfig();
  const merges = config.merge || {};
  
  // 遍历前几行查找"工序＼日期"
  for (let r = 0; r < Math.min(5, sheet.length); r++) {
    // 检查普通单元格
    if (sheet[r] && sheet[r][2] && // 检查第3列（c列）
        (sheet[r][2].v === '工序＼日期' || 
         sheet[r][2].m === '工序＼日期' || 
         sheet[r][2].v?.toString().includes('工序＼日期'))) {
      return r + 1; // 返回第二行（日期行）
    }
    
    // 检查合并单元格
    for (let key in merges) {
      const merge = merges[key];
      if (merge.r >= 0 && merge.r <= 1 && // 在第1-2行范围内
          merge.c === 2 && // 在第3列（c列）
          sheet[merge.r] && 
          sheet[merge.r][merge.c] &&
          (sheet[merge.r][merge.c].v === '工序＼日期' ||
           sheet[merge.r][merge.c].m === '工序＼日期' ||
           sheet[merge.r][merge.c].v?.toString().includes('工序＼日期'))) {
        return merge.r + merge.rs; // 返回合并单元格的最后一行
      }
    }
  }
  return -1;
}

// 修改查找工程编号行的函数，返回所有工程编号行
const findAllProjectNumberRows = () => {
  const sheet = window.luckysheet.getSheetData()
  if (!sheet) return []
  
  const projectRows = []
  // 遍历第一列查找所有"工程编号"
  for (let r = 0; r < sheet.length; r++) {
    if (sheet[r] && sheet[r][0] && 
        (sheet[r][0].v === '工程编号' || 
         sheet[r][0].m === '工程编号' || 
         sheet[r][0].v?.toString().includes('工程编号'))) {
      projectRows.push(r)
    }
  }
  return projectRows
}

// 获取下一个工程编号行
const getNextProjectRow = (currentRow) => {
  const allProjectRows = findAllProjectNumberRows()
  const currentIndex = allProjectRows.indexOf(currentRow)
  if (currentIndex === -1 || currentIndex === allProjectRows.length - 1) {
    // 如果是最后一个工程编号，返回表格最后一行
    const sheet = window.luckysheet.getSheetData()
    return sheet ? sheet.length : currentRow + 10
  }
  return allProjectRows[currentIndex + 1]
}

// 添加格式化数字的函数
const formatNumber = (numStr) => {
    if (!numStr) return '';
    // 将字符串转为数字并取整数部分
    return String(parseInt(numStr));
}

// 修改查找标题行的函数
const findTitleCell = () => {
  const sheet = window.luckysheet.getSheetData();
  if (!sheet) return null;
  
  // 获取当前sheet的配置信息
  const config = window.luckysheet.getConfig();
  const merges = config.merge || {};
  
  // 检查第一行是否包含标题
  if (sheet[0]) {
    // 先检查合并单元格（因为标题通常是合并的）
    for (let key in merges) {
      const merge = merges[key];
      if (merge.r === 0 && // 在第一行
          sheet[merge.r] && 
          sheet[merge.r][merge.c] &&
          sheet[merge.r][merge.c].v) {
        // 输出找到的内容以便调试
        console.log('Found merged cell content:', sheet[merge.r][merge.c].v);
        if (typeof sheet[merge.r][merge.c].v === 'string' && 
            sheet[merge.r][merge.c].v.includes('水冷却器生产计划')) {
          return { row: 0, col: merge.c };
        }
      }
    }

    // 如果在合并单元格中没找到，检查普通单元格
    for (let c = 0; c < sheet[0].length; c++) {
      const cell = sheet[0][c];
      // 输出找到的内容以便调试
      if (cell && cell.v) {
        console.log('Found cell content:', cell.v);
        if (typeof cell.v === 'string' && cell.v.includes('水冷却器生产计划')) {
          return { row: 0, col: c };
        }
      }
    }
  }
  return null;
};

// 处理确认按钮点击
const handleConfirm = () => {
  dialogVisible.value = false
  ElMessage({
    type: 'success',
    message: '操作已确认'
  })
}

// 修改获取工程编号和规格型号的函数
const getProjectAndSpec = () => {
  const sheet = window.luckysheet.getSheetData()
  console.log('开始获取数据，sheet:', sheet)
  
  if (!sheet) {
    console.error('sheet数据为空')
    return { error: 'sheet数据为空' }
  }

  const projectSpecs = []
  const excludeColors = ['#FFFFFF', '#fff', '#FFF', 'white', '']
  
  const isValidColor = (color) => {
    if (!color) return false
    return !excludeColors.includes(color.toUpperCase())
  }

  // 获取年月信息的函数
  const getYearMonth = (col) => {
    const config = window.luckysheet.getConfig()
    const merges = config.merge || {}
    
    for (let key in merges) {
      const merge = merges[key]
      if (merge.r === 0 && col >= merge.c && col < merge.c + merge.cs) {
        return sheet[merge.r][merge.c]?.v
      }
    }
    return sheet[0][col]?.v
  }
  
  // 1. 先找到工序列表的起始行
  let processStartRow = -1
  const config = window.luckysheet.getConfig()
  const merges = config.merge || {}
  
  // 检查合并单元格中的工序标题
  for (let key in merges) {
    const merge = merges[key]
    // 检查第一行的合并单元格
    if (merge.r === 0 && merge.c === 2) { // C列
      const cellValue = sheet[merge.r][merge.c]?.v?.toString() || ''
      console.log('检查合并单元格:', cellValue)
      if (cellValue.includes('工序')) {
        processStartRow = merge.r + merge.rs // 工序从合并单元格下一行开始
        console.log('找到工序起始行:', processStartRow)
        break
      }
    }
  }

  if (processStartRow === -1) {
    console.error('未找到工序列表起始行')
    return { error: '未找到工序列表' }
  }

  // 2. 遍历查找所有规格型号组
  let currentRow = 0
  while (currentRow < sheet.length) {
    const firstColValue = sheet[currentRow]?.[0]?.v?.toString() || ''
    console.log('检查行:', currentRow, '第一列值:', firstColValue)

    if (firstColValue.includes('规格型号')) {
      const specValue = sheet[currentRow][1]?.v
      const projectNumber = sheet[currentRow - 2][1]?.v
      
      console.log('找到规格型号行:', {
        row: currentRow,
        specValue,
        projectNumber,
        firstColValue
      })
      
      if (specValue && projectNumber) {
        console.log('找到有效的规格型号组:', {
          row: currentRow,
          specValue,
          projectNumber
        })
        
        const validProcesses = []
        
        // 检查每个工序行
        for (let processRow = processStartRow; processRow < processStartRow + 11; processRow++) {
          const processName = sheet[processRow][2]?.v?.toString()
          if (!processName) {
            console.log('跳过空工序行:', processRow)
            continue
          }
          
          console.log('检查工序行:', {
            row: processRow,
            processName
          })
          
          // 检查该行的所有单元格是否有非白色背景
          for (let col = 3; col < sheet[processRow].length; col++) {
            const cell = sheet[processRow][col]
            const backgroundColor = cell?.bg || cell?.bgc
            
            if (backgroundColor && isValidColor(backgroundColor)) {
              // 获取该列的年月和日期
              const yearMonth = getYearMonth(col)
              const day = sheet[1][col]?.v
              
              console.log('找到有效颜色的单元格:', {
                process: processName,
                row: processRow,
                column: col,
                yearMonth,
                day,
                backgroundColor
              })

              if (yearMonth && day) {
                // 解析年月
                const matches = yearMonth.toString().match(/(\d{4})年(\d{1,2})月/)
                if (matches) {
                  const year = matches[1]
                  const month = matches[2].padStart(2, '0')
                  const dayStr = day.toString().padStart(2, '0')
                  const dateStr = `${year}-${month}-${dayStr}`
                  
                  validProcesses.push({
                    process: processName,
                    row: processRow,
                    planDate: dateStr
                  })
                }
              }
              
              break // 找到第一个有效颜色就停止
            }
          }
        }

        if (validProcesses.length > 0) {
          projectSpecs.push({
            projectNumber,
            specValue,
            validProcesses
          })
        } else {
          console.log('未找到有效工序:', {
            projectNumber,
            specValue
          })
        }
      }
      
      currentRow += 11
    } else {
      currentRow++
    }
  }

  if (projectSpecs.length > 0) {
    console.log('找到的规格型号组:', projectSpecs)
    return projectSpecs
  }

  console.error('未找到任何有效数据')
  return { error: '未找到任何有效的工程编号和规格型号' }
}

// 添加日期计算函数
const calculatePurchaseDate = (dateStr, cycleDays) => {
  const date = new Date(dateStr)
  date.setDate(date.getDate() - cycleDays)
  
  // 格式化日期为 yyyy-MM-dd
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  
  return `${year}-${month}-${day}`
}

// 修改 getAllSpecsFromSheet 函数，返回所有组的信息
const getAllSpecsFromSheet = () => {
  const sheet = window.luckysheet.getSheetData()
  const groups = []
  const GROUP_SIZE = 11 // 每组的行数
  
  let currentRow = 0
  while (currentRow < sheet.length) {
    const firstCell = sheet[currentRow]?.[0]
    if (firstCell?.v && firstCell.v.toString().includes('工程编号')) {
      // 找到规格型号（工程编号行后2行）
      const specRow = currentRow + 2
      const specCell = sheet[specRow]?.[1] // B列
      
      if (specCell?.v) {
        groups.push({
          startRow: currentRow,
          specValue: specCell.v,
          projectNumber: sheet[currentRow][1]?.v // 工程编号值
        })
        console.log('找到组:', {
          startRow: currentRow,
          specValue: specCell.v,
          projectNumber: sheet[currentRow][1]?.v
        })
      }
      
      // 移动到下一组的开始
      currentRow += GROUP_SIZE
    } else {
      currentRow++
    }
  }

  if (groups.length === 0) {
    console.warn('未找到任何规格型号')
    return { error: '未找到任何有效的规格型号' }
  }

  // 收集所有规格型号
  const specs = [...new Set(groups.map(g => g.specValue))]
  console.log('找到的所有规格型号:', specs)
  
  return {
    specValues: specs,
    groups: groups // 返回组信息，用于后续处理
  }
}

// 添加一个防抖标记
let isProcessing = false;

const hook = {
  cellUpdateBefore: async function(r, c, value) {
    const firstColValue = window.luckysheet.getCellValue(r, 0);
    if (c !== 1 || firstColValue !== '工程编号') {
        return true;
    }

    const actualValue = value && typeof value.toString === 'function' ? value.toString().trim() : '';
    if (!actualValue) return true;

    // 防止重复处理
    const cellKey = `${r}-${c}`;
    if (processedProjectNumbers.has(cellKey) && processedProjectNumbers.get(cellKey) === actualValue) {
      return true;
    }

    try {
      // 标记正在处理
      if (isProcessing) {
        console.log('已有处理进行中，跳过');
        return true;
      }
      isProcessing = true;

      // 获取工程编号详情
      const response = await getProcurementPlansBySpecs(actualValue);
      
      if (response && response.data) {
        const apiData = response.data;
        
        // 找到当前工程编号所在组的起始行
        const currentRow = r;
        
        // 获取下一个工程编号的位置
        const nextProjectRow = getNextProjectRow(currentRow);
        
        // 计算可用行数
        const availableRows = nextProjectRow - currentRow - 1;
        
        // 找到入库行
        const sheetData = window.luckysheet.getSheetData();
        let storageRow = -1;
        
        // 在可用范围内查找入库行
        for (let i = currentRow; i < nextProjectRow; i++) {
          const firstCell = sheetData[i] && sheetData[i][0];
          if (firstCell && firstCell.v && typeof firstCell.v === 'string' && firstCell.v.includes('入库')) {
            storageRow = i;
            break;
          }
        }

        // 如果找到入库行，查找第一个数字及其对应日期
        let storageDate = '';
        if (storageRow !== -1) {
          for (let c = 1; c < (sheetData[storageRow] || []).length; c++) {
            const cell = sheetData[storageRow][c];
            if (cell && cell.v && !isNaN(cell.v)) {
              const dateCell = sheetData[1] && sheetData[1][c];
              if (dateCell && dateCell.v && !isNaN(dateCell.v)) {
                const day = parseInt(dateCell.v);
                const config = window.luckysheet.getConfig();
                const merges = config.merge || {};
                
                let yearMonth = '';
                for (let key in merges) {
                  const merge = merges[key];
                  if (merge.r === 0 && c >= merge.c && c <= merge.c + merge.cs - 1) {
                    yearMonth = sheetData[merge.r][merge.c] && sheetData[merge.r][merge.c].v || '';
                    break;
                  }
                }
                
                if (yearMonth) {
                  const match = yearMonth.match(/(\d{4})年(\d{1,2})月/);
                  if (match) {
                    const year = match[1];
                    const month = match[2].padStart(2, '0');
                    storageDate = `${year}-${month}-${day.toString().padStart(2, '0')}`;
                    break;
                  }
                }
              }
            }
          }
        }

        if (availableRows > 0) {
          let currentRow = r + 1;
          const dataToFill = [
            formatNumber(apiData.quantity),
            apiData.model,
            apiData.manufactureNumber,
            apiData.orderUnit,
            apiData.endUser,
            apiData.customerNumber,
            apiData.paintColor,
            apiData.paintThickness,
            formatDate(apiData.deliveryDate),
            storageDate
          ];

          const rowsToFill = Math.min(availableRows, dataToFill.length);
          for (let i = 0; i < rowsToFill; i++) {
            if (dataToFill[i] !== undefined) {
              window.luckysheet.setCellValue(currentRow + i, 1, dataToFill[i]);
            }
          }
        }

        window.luckysheet.refresh();
        
        // 记录已处理的工程编号
        processedProjectNumbers.set(cellKey, actualValue);
      } else {
        console.warn('工程编号详情为空:', actualValue);
      }
    } catch (error) {
      console.error('处理工程编号失败:', error);
    } finally {
      isProcessing = false;
    }
    
    return true;
  },

  cellUpdated: async function (r, c, oldValue, newValue, isRefresh) {
    // 检查是否是工程编号行的第二列
    const projectRows = findAllProjectNumberRows();
    if (c === 1 && projectRows.includes(r)) {
      const actualValue = newValue.v || newValue.m || newValue;
      
      if (window.skipSearch) {
        window.skipSearch = false;
        if (actualValue && actualValue.trim() !== '') {
          fetchAndFillProjectDetails(actualValue, r);
        }
        return;
      }

      if (actualValue !== oldValue?.v) {
        try {
          const searchResponse = await WaterCoolingProgramApi.getWaterCoolingCodeListProgramByCode(actualValue);
          console.log('searchResponse', searchResponse);
          if (searchResponse && searchResponse.length > 0) {
            const cellInfo = {
              row: r,
              col: c,
              left: 0,
              top: 0
            };

            for (let i = 0; i < r; i++) {
              cellInfo.top += 25;
            }
            for (let i = 0; i < c; i++) {
              cellInfo.left += 100;
            }

            openSelectionDialog(searchResponse, selectedProjectNumber => {
              window.skipSearch = true;
              window.luckysheet.setCellValue(r, c, selectedProjectNumber);
            }, cellInfo);
          } else {
            const existingDialog = document.getElementById('project-selection-dialog');
            if (existingDialog) {
              existingDialog.style.display = 'none';
            }
            ElMessage.warning('未找到匹配的工程编号');
          }
        } catch (error) {
          console.error('模糊查询接口请求失败:', error);
          ElMessage.error('搜索工程编号失败');
        }
      }
    }
  },

  // 使用原生DOM覆盖div实现Excel风格行列高亮，完全不干扰选择
  cellMousedown: function(cell, position) {
    console.log('cellMousedown 事件触发', position);
    if (!position) return true;
    
    // 记录单击点的坐标
    const mouseEvent = window.event || {};
    
    // 短延迟，等待选择完成
    setTimeout(function() {
      try {
        // 1. 移除可能已存在的高亮元素
        var existingHighlights = document.querySelectorAll('.luckysheet-highlight-overlay');
        for (var i = 0; i < existingHighlights.length; i++) {
          if (existingHighlights[i].parentNode) {
            existingHighlights[i].parentNode.removeChild(existingHighlights[i]);
          }
        }
        
        // 2. 获取表格容器
        var gridContainer = document.querySelector('.luckysheet-grid-window');
        if (!gridContainer) {
          console.log('找不到表格容器');
          return;
        }
        
        // 3. 找到当前单元格在屏幕上的位置（使用LuckySheet提供的DOM元素）
        var cellElement = document.querySelector('.luckysheet-cell-selected');
        if (!cellElement) {
          console.log('找不到被选中的单元格');
          return;
        }
        
        // 4. 获取单元格的位置和尺寸
        var cellRect = cellElement.getBoundingClientRect();
        var containerRect = gridContainer.getBoundingClientRect();
        
        // 计算相对于容器的位置
        var cellTop = cellRect.top - containerRect.top + gridContainer.scrollTop;
        var cellLeft = cellRect.left - containerRect.left + gridContainer.scrollLeft;
        var cellHeight = cellRect.height;
        var cellWidth = cellRect.width;
        
        console.log('单元格位置:', { top: cellTop, left: cellLeft, height: cellHeight, width: cellWidth });
        
        // 5. 创建行高亮覆盖层
        var rowHighlight = document.createElement('div');
        rowHighlight.className = 'luckysheet-highlight-overlay luckysheet-row-highlight';
        rowHighlight.setAttribute('style', 
          'position: absolute; ' +
          'top: ' + cellTop + 'px; ' +
          'left: 0; ' +
          'width: 100%; ' +
          'height: ' + cellHeight + 'px; ' +
          'background-color: rgba(135, 206, 250, 0.15); ' +
          'pointer-events: none; ' +
          'z-index: 100;'
        );
        gridContainer.appendChild(rowHighlight);
        
        // 6. 创建列高亮覆盖层
        var colHighlight = document.createElement('div');
        colHighlight.className = 'luckysheet-highlight-overlay luckysheet-col-highlight';
        colHighlight.setAttribute('style', 
          'position: absolute; ' +
          'top: 0; ' +
          'left: ' + cellLeft + 'px; ' +
          'width: ' + cellWidth + 'px; ' +
          'height: 100%; ' +
          'background-color: rgba(135, 206, 250, 0.15); ' +
          'pointer-events: none; ' +
          'z-index: 99;'
        );
        gridContainer.appendChild(colHighlight);
        
        // 7. 添加自动清除
        setTimeout(function() {
          var highlights = document.querySelectorAll('.luckysheet-highlight-overlay');
          for (var i = 0; i < highlights.length; i++) {
            highlights[i].style.transition = 'opacity 1s';
            highlights[i].style.opacity = '0';
            
            (function(element) {
              setTimeout(function() {
                if (element && element.parentNode) {
                  element.parentNode.removeChild(element);
                }
              }, 155000);
            })(highlights[i]);
          }
        }, 5000);
        
        console.log('DOM高亮设置完成');
      } catch (error) {
        console.error('DOM高亮处理出错:', error);
      }
    }, 100);
    
    return true;
  },

  cellMouseup: function(cell, position) {
    console.log('cellMouseup 事件触发', position);
    return true;
  },

  cellEditBefore: function(r, c) {
    console.log('cellEditBefore 事件触发', r, c);
    const cellKey = `${r}-${c}`;
    processedProjectNumbers.delete(cellKey);
    return true;
  },

  cellClick: function(cell, position) {
    console.log('cellClick 事件触发', position);
    return true;
  }
};

// 添加一个单独的高亮函数，便于在不同事件中调用
function highLightRowAndCol(position) {
  if (!position) {
    console.log('position为空，无法高亮');
    return;
  }
  
  console.log('尝试高亮行列:', position);
  
  try {
    // 获取当前选中的单元格位置
    const r = position.r;
    const c = position.c;
    
    // 获取表格数据
    const sheetData = window.luckysheet.getSheetData();
    if (!sheetData) {
      console.log('无法获取表格数据');
      return;
    }
    
    // 计算最大行列
    const maxRow = sheetData.length || 1000;
    const maxCol = (sheetData[0] && sheetData[0].length) || 100;
    
    console.log(`表格尺寸: ${maxRow}行 x ${maxCol}列`);
    
    // 设置行列高亮
    const ranges = [
      // 行高亮
      {
        row: [r, r],
        column: [0, maxCol - 1]
      },
      // 列高亮
      {
        row: [0, maxRow - 1],
        column: [c, c]
      }
    ];
    
    console.log('准备设置高亮范围:', JSON.stringify(ranges));
    
    // 清除之前的高亮
    window.luckysheet.clearRangeShow();
    
    // 应用高亮效果，使用更明显的颜色
    window.luckysheet.setRangeShow(ranges, {
      show: true,
      backgroundColor: 'rgba(103, 173, 255, 0.3)'
    });
    
    console.log('高亮设置完成');
  } catch (error) {
    console.error('设置行列高亮失败 - 详细错误:', error);
  }
}

/**
 * 打开工程编号选择对话框
 * @param {Array} projectList - 工程编号列表
 * @param {Function} onSelect - 选择后回调函数
 * @param {Object} cellInfo - 单元格信息
 */
function openSelectionDialog(projectList, onSelect, cellInfo) {
    // 如果对话框已经打开，直接返回
    if (isDialogOpen) {
        return;
    }

    // 设置对话框打开标记
    isDialogOpen = true;

    // 检查是否为空数组或无效数据
    if (!projectList || !Array.isArray(projectList) || projectList.length === 0) {
        console.log('无匹配数据');
        isDialogOpen = false;  // 重置标记
        return;
    }

    const dialogId = 'project-selection-dialog';
    let dialog = document.getElementById(dialogId);

    if (!dialog) {
        dialog = document.createElement('div');
        dialog.id = dialogId;
        dialog.style.position = 'fixed';
        dialog.style.background = '#fff';
        dialog.style.border = '1px solid #dcdfe6';
        dialog.style.borderRadius = '4px';
        dialog.style.padding = '10px';
        dialog.style.zIndex = '10000';
        dialog.style.width = '300px';
        dialog.style.maxHeight = '400px';
        dialog.style.overflowY = 'auto';
        dialog.style.boxShadow = '0 2px 12px 0 rgba(0, 0, 0, 0.1)';
        dialog.style.left = '50%';
        dialog.style.top = '50%';
        dialog.style.transform = 'translate(-50%, -50%)';
        document.body.appendChild(dialog);
    }

    // 更新列表内容
    dialog.innerHTML = `
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; padding-bottom: 8px; border-bottom: 1px solid #eee;">
            <span style="font-weight: bold;">请选择工程编号</span>
            <span style="cursor: pointer; color: #909399;" onclick="document.getElementById('${dialogId}').style.display='none'">✕</span>
        </div>
        <ul style="list-style: none; padding: 0; margin: 0;"></ul>
    `;
    
    const ul = dialog.querySelector('ul');

    projectList.forEach(item => {
        const li = document.createElement('li');
        li.textContent = item;
        li.style.cursor = 'pointer';
        li.style.padding = '8px 12px';
        li.style.transition = 'all 0.3s';
        li.style.borderRadius = '4px';
        
        li.addEventListener('mouseover', () => {
            li.style.backgroundColor = '#f5f7fa';
        });
        li.addEventListener('mouseout', () => {
            li.style.backgroundColor = 'transparent';
        });
        
        li.addEventListener('click', () => {
            onSelect(item);
            dialog.style.display = 'none';
        });
        
        ul.appendChild(li);
    });

    dialog.style.display = 'block';

    // 清理函数
    const cleanup = () => {
        dialog.remove();
        isDialogOpen = false;  // 重置标记
    };

    // 修改关闭按钮点击事件
    dialog.querySelector('span[onclick]').onclick = () => {
        cleanup();
    };

    // 修改选项点击事件
    dialog.addEventListener('click', (e) => {
        if (e.target.closest('li')) {
            onSelect(e.target.textContent);
            cleanup();
        }
    });
}

/**
 *  获取工程编号详细信息并填充数据
 *  @param {string} projectNumber - 工程编号
 *  @param {number} row - 目标行号
 */
async function fetchAndFillProjectDetails(projectNumber, row) {
    try {
        console.log('开始调用详细数据接口, 工程编号:', projectNumber);
        const response = await WaterCoolingProgramApi.getWaterCoolingProgramByCode(projectNumber);
        console.log('API 响应:', response);

        //if (response && (response.code === 200 || response.customerNumber)) {
		if (response) {
            const apiData = response.data || response;
            console.log('获取到的数据:', apiData);

            const formatDate = (dateString) => dateString ? dateString.split(' ')[0] : '';

            // 查找入库日期行
            const sheetData = window.luckysheet.getSheetData();
            let storageRow = -1;
            for (let r = 0; r < sheetData.length; r++) {
                if (sheetData[r] && sheetData[r][0] && 
                    sheetData[r][0].v && 
                    sheetData[r][0].v.toString().includes('入库')) {
                    storageRow = r;
                    break;
                }
            }

            // 如果找到入库行，查找第一个数字及其对应日期
            let storageDate = '';
            if (storageRow !== -1) {
                // 遍历入库行找到第一个数字
                for (let c = 1; c < sheetData[storageRow].length; c++) {
                    const cell = sheetData[storageRow][c];
                    if (cell && cell.v && !isNaN(cell.v)) {
                        // 找到数字后，获取该列第二行的日期
                        const dateCell = sheetData[1][c];  // 获取第二行的单元格
                        if (dateCell && dateCell.v && !isNaN(dateCell.v)) {
                            const day = parseInt(dateCell.v);  // 从第二行获取日期
                            const config = window.luckysheet.getConfig();
                            const merges = config.merge || {};
                            
                            // 获取该列的第一行单元格
                            const topCell = sheetData[0][c];
                            const leftCell = sheetData[0][c-1];
                            
                            // 检查是否是合并单元格
                            let yearMonth = '';
                            for (let key in merges) {
                                const merge = merges[key];
                                if (merge.r === 0 && c >= merge.c && c <= merge.c + merge.cs - 1) {
                                    // 在合并单元格范围内
                                    yearMonth = sheetData[merge.r][merge.c].v;
                                    break;
                                }
                            }

                            // 如果不是合并单元格，检查三种情况
                            if (!yearMonth) {
                                if (topCell && topCell.v && topCell.v.toString().includes('年')) {
                                    // 情况1：日期正上方有年月
                                    yearMonth = topCell.v;
                                } else if (leftCell && !leftCell.v && c > 1) {
                                    // 情况2：左边格子为空，使用再左边的年月
                                    for (let i = c - 2; i >= 0; i--) {
                                        if (sheetData[0][i] && sheetData[0][i].v && sheetData[0][i].v.toString().includes('年')) {
                                            yearMonth = sheetData[0][i].v;
                                            break;
                                        }
                                    }
                                }
                            }

                            // 解析年月
                            if (yearMonth) {
                                const matches = yearMonth.match(/(\d{4})年(\d{1,2})月/);
                                if (matches) {
                                    const year = matches[1];
                                    const month = matches[2].padStart(2, '0');
                                    const dayStr = day.toString().padStart(2, '0');
                                    storageDate = `${year}-${month}-${dayStr}`;
                                }
                            }
                            break;
                        }
                    }
                }
            }

            const nextProjectRow = getNextProjectRow(row);
            const availableRows = nextProjectRow - row - 1;

            if (availableRows > 0) {
                let currentRow = row + 1;
                const dataToFill = [
                    formatNumber(apiData.quantity),  
                    apiData.model,
                    apiData.manufactureNumber,
                    apiData.orderUnit,
                    apiData.endUser,
                    apiData.customerNumber,
                    apiData.paintColor,
                    apiData.paintThickness,
                    formatDate(apiData.deliveryDate),
                    storageDate // 使用找到的入库日期
                ];

                const rowsToFill = Math.min(availableRows, dataToFill.length);
                for (let i = 0; i < rowsToFill; i++) {
                    window.luckysheet.setCellValue(currentRow + i, 1, dataToFill[i]);
                }
            }

            window.luckysheet.refresh();
        } else {
            ElMessage.warning('⚠️ 获取工程编号详情为空！'+projectNumber);
        }
    } catch (error) {
        console.error('获取工程编号详情失败:', error);
        ElMessage.error('获取工程编号详情失败！');
    }
}


const loadExcel = (evt) => {
  const files = evt.target.files
  if (files == null || files.length == 0) {
    alert('No files wait for import')
    return
  }

  let name = files[0].name
  let suffixArr = name.split('.'),
    suffix = suffixArr[suffixArr.length - 1]
  if (suffix != 'xlsx') {
    alert('Currently only supports the import of xlsx files')
    return
  }
  LuckyExcel.transformExcelToLucky(files[0], function (exportJson, luckysheetfile) {
    if (exportJson.sheets == null || exportJson.sheets.length == 0) {
      alert('Failed to read the content of the excel file, currently does not support xls files!')
      return
    }
    console.log('exportJson', exportJson)
    jsonData.value = exportJson

    window.luckysheet.destroy()

    window.luckysheet.create({
      container: 'luckysheet',
      lang: 'zh',
      showinfobar: false,
      data: exportJson.sheets,
      title: exportJson.info.name,
      userInfo: exportJson.info.name.creator,
      hook: hook
    })
  })
}

// 修改模板选择函数
const selectExcel = async (url) => {
  if (!url) return
  
  try {
    isLoading.value = true
    isMaskShow.value = true // 显示加载提示

    // 获取模板文件
    const response = await fetch(url)
    if (!response.ok) {
      throw new Error('模板下载失败')
    }
    const blob = await response.blob()

    // 使用 LuckyExcel 加载数据
    LuckyExcel.transformExcelToLucky(blob, function(exportJson, luckysheetfile) {
    if (exportJson.sheets == null || exportJson.sheets.length == 0) {
        ElMessage.error('模板数据为空');
        return;
    }

      // 重新创建表格
      window.luckysheet.destroy();
    window.luckysheet.create({
        container: 'luckysheet',
        lang: 'zh',
      showinfobar: false,
      data: exportJson.sheets,
        hook: hook,
        showtoolbar: true,
        showtoolbarConfig: {
          undoRedo: true, // 撤销重做
          paintFormat: false, // 格式刷
          currencyFormat: false, // 货币格式
          percentageFormat: false, // 百分比格式
          numberDecrease: false, // 减少小数位数
          numberIncrease: false, // 增加小数位数
          moreFormats: false, // 更多格式
          font: true, // 字体
          fontSize: true, // 字号
          bold: true, // 粗体
          italic: false, // 斜体
          strikethrough: false, // 删除线
          underline: false, // 下划线
          textColor: true, // 文字颜色
          fillColor: true, // 单元格颜色
          border: true, // 边框
          mergeCell: true, // 合并单元格
          horizontalAlignMode: true, // 水平对齐
          verticalAlignMode: true, // 垂直对齐
          textWrapMode: true, // 文字换行
          textRotateMode: false, // 文字旋转
          image: false, // 插入图片
          link: false, // 插入链接
          chart: false, // 图表
          postil: false, // 批注
          pivotTable: false, // 数据透视表
          function: false, // 公式
          frozenMode: true, // 冻结方式
          sortAndFilter: true, // 排序和筛选
          conditionalFormat: false, // 条件格式
          dataVerification: false, // 数据验证
          splitColumn: false, // 分列
          screenshot: false, // 截图
          findAndReplace: false, // 查找替换
          protection: false, // 工作表保护
          print: false // 打印
        },
        created: function() {
          console.log('Luckysheet 创建完成');
        },
        mounted: function() {
          console.log('Luckysheet 挂载完成');
          
          // 多次尝试设置冻结，确保生效
          const trySetFrozen = (attempts = 0) => {
            if (attempts >= 5) return; // 最多尝试5次
            
            setTimeout(() => {
              try {
                window.luckysheet.setFrozen({
                  type: 'rangeRow',
                  range: {
                    row_focus: 2,
                    column_focus: 0
                  }
                });
                
                // 验证是否成功设置
                const config = window.luckysheet.getConfig();
                if (!config.frozen) {
                  console.log(`第 ${attempts + 1} 次尝试设置冻结`);
                  trySetFrozen(attempts + 1);
                } else {
                  console.log('冻结设置成功');
                }
              } catch (error) {
                console.error('设置冻结失败:', error);
                trySetFrozen(attempts + 1);
              }
            }, 500 * (attempts + 1)); // 递增延时
          };
          
          trySetFrozen();
        }
      });

      ElMessage.success('模板加载成功');
      selected.value = ''; // 重置选择
    });

  } catch (error) {
    console.error('加载模板失败:', error);
    ElMessage.error('加载模板失败');
  } finally {
    isLoading.value = false;
    isMaskShow.value = false; // 隐藏加载提示
  }
}

/**
 * 导出Excel
 */
const downloadExcel = () => {
  // 只保留第二列有值的行
  let sheets = luckysheet.getAllSheets()
  sheets = sheets.map(sheet => {
    if (!sheet.data) return sheet
    const data = sheet.data
    const result = []
    const HEADER_ROWS = 2 // 表头行数，如有变化请调整
    const GROUP_SIZE = 11 // 每组行数，如有变化请调整
    // 先保留表头
    for (let i = 0; i < HEADER_ROWS; i++) {
      if (data[i]) result.push(data[i])
    }
    // 从表头后开始分组
    for (let i = HEADER_ROWS; i < data.length; ) {
      if (
        data[i] &&
        data[i][0] && String(data[i][0].v || '').trim() === '工程编号' &&
        data[i][1] && String(data[i][1].v || '').trim() !== ''
      ) {
        // 保留这个组的11行
        for (let j = 0; j < GROUP_SIZE && (i + j) < data.length; j++) {
          result.push(data[i + j])
        }
        i += GROUP_SIZE
      } else {
        i++
      }
    }
    // 只保留到最后一个"入库日期"那一行为止
    let lastIndex = -1;
    for (let i = result.length - 1; i >= 0; i--) {
      if (
        result[i] &&
        result[i][0] &&
        String(result[i][0].v || '').trim() === '入库日期'
      ) {
        lastIndex = i;
        break;
      }
    }
    const finalResult = lastIndex >= 0 ? result.slice(0, lastIndex + 1) : result;
    return { ...sheet, data: finalResult }
  })
  exportExcel(sheets, '下载')
}

/**
 * 保存文档
 */

const saveDocAndClose = async () => {
  // 创建进度条
  const loading = ElLoading.service({
    lock: true,
    text: '保存中...',
    background: 'rgba(0, 0, 0, 0.7)'
  })

  try {
    let sheets = window.luckysheet.getAllSheets()
    // 只保留第二列有值的行
    sheets = sheets.map(sheet => {
      if (!sheet.data) return sheet
      const data = sheet.data
      const result = []
      const HEADER_ROWS = 2 // 表头行数，如有变化请调整
      const GROUP_SIZE = 11 // 每组行数，如有变化请调整
      // 先保留表头
      for (let i = 0; i < HEADER_ROWS; i++) {
        if (data[i]) result.push(data[i])
      }
      // 从表头后开始分组
      for (let i = HEADER_ROWS; i < data.length; ) {
        if (
          data[i] &&
          data[i][0] && String(data[i][0].v || '').trim() === '工程编号' &&
          data[i][1] && String(data[i][1].v || '').trim() !== ''
        ) {
          // 保留这个组的11行
          for (let j = 0; j < GROUP_SIZE && (i + j) < data.length; j++) {
            result.push(data[i + j])
          }
          i += GROUP_SIZE
        } else {
          i++
        }
      }
      // 只保留到最后一个"入库日期"那一行为止
      let lastIndex = -1;
      for (let i = result.length - 1; i >= 0; i--) {
        if (
          result[i] &&
          result[i][0] &&
          String(result[i][0].v || '').trim() === '入库日期'
        ) {
          lastIndex = i;
          break;
        }
      }
      const finalResult = lastIndex >= 0 ? result.slice(0, lastIndex + 1) : result;
      return { ...sheet, data: finalResult }
    })
    const userStore = useUserStore()
    
    const docData = {
      id: props.docId,
      title: '-' + userStore.user.nickname + '-' + getCurrentDateTime(),
      content: JSON.stringify(sheets),
      createrusername: userStore.user.nickname,
      createuserid: userStore.user.id,
      createTime: new Date().toISOString(),
      processInstanceId: docInstanceid.value,
      processKey: props.processKey
    }

    if (docData.id && docData.id != '') {
      const response = await DocApi.updateDoc(docData)
      if (response || response > 0) {
        ElMessage.success('更新成功')
      }
    } else {
      const response = await DocApi.createDoc(docData)
      if (response || response > 0) {
        ElMessage.success('保存成功')
      }
    }

    close()
  } catch (error) {
    console.error('保存文档失败:', error)
    ElMessage.error('保存失败')
  } finally {
    // 无论成功失败都关闭进度条
    loading.close()
  }
}

function getCurrentDateTime() {
    const now = new Date();
    const year = now.getFullYear();
    const month = (now.getMonth() + 1).toString().padStart(2, '0');
    const day = now.getDate().toString().padStart(2, '0');
    const hours = now.getHours().toString().padStart(2, '0');
    const minutes = now.getMinutes().toString().padStart(2, '0');
    const seconds = now.getSeconds().toString().padStart(2, '0');
    //return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
    return `${year}-${month}-${day}`;
}

/**
 * 保存并提交文档
 */
 const submmitDocAndClose = async () => {
  // 创建进度条
  const loading = ElLoading.service({
    lock: true,
    text: '保存并提交中...',
    background: 'rgba(0, 0, 0, 0.7)'
  })

  console.info("保存并提交文档")
  try {
    let sheets = window.luckysheet.getAllSheets()
    // 只保留第二列有值的行
    sheets = sheets.map(sheet => {
      if (!sheet.data) return sheet
      const data = sheet.data
      const result = []
      const HEADER_ROWS = 2 // 表头行数，如有变化请调整
      const GROUP_SIZE = 11 // 每组行数，如有变化请调整
      // 先保留表头
      for (let i = 0; i < HEADER_ROWS; i++) {
        if (data[i]) result.push(data[i])
      }
      // 从表头后开始分组
      for (let i = HEADER_ROWS; i < data.length; ) {
        if (
          data[i] &&
          data[i][0] && String(data[i][0].v || '').trim() === '工程编号' &&
          data[i][1] && String(data[i][1].v || '').trim() !== ''
        ) {
          // 保留这个组的11行
          for (let j = 0; j < GROUP_SIZE && (i + j) < data.length; j++) {
            result.push(data[i + j])
          }
          i += GROUP_SIZE
        } else {
          i++
        }
      }
      // 只保留到最后一个"入库日期"那一行为止
      let lastIndex = -1;
      for (let i = result.length - 1; i >= 0; i--) {
        if (
          result[i] &&
          result[i][0] &&
          String(result[i][0].v || '').trim() === '入库日期'
        ) {
          lastIndex = i;
          break;
        }
      }
      const finalResult = lastIndex >= 0 ? result.slice(0, lastIndex + 1) : result;
      return { ...sheet, data: finalResult }
    })
    // 直接使用原始数据，不处理列宽
    const docData = {
      id: props.docId,
      title: '-' + userStore.user.nickname + '-' + getCurrentDateTime(),
      content: JSON.stringify(sheets),
      createrusername: userStore.user.nickname,
      createuserid: userStore.user.id,
      createTime: new Date().toISOString(),
      processInstanceId: docInstanceid.value,
      processKey: props.processKey
    }
 
    console.log('docData', docData)
    const response11 = await DocApi.submmitDoc(docData)
    console.log('response11', response11)
    if (response11 || response11>0) {
      ElMessage.success('保存并提交成功')
    }
    // 关闭当前页签
    close()
  } catch (error) {
    console.error('保存并提交文档失败:', error)
    ElMessage.error('保存并提交失败')
  } finally {
    // 无论成功失败都关闭进度条
    loading.close()
  }
}

// 添加一个初始化缩放的方法
const initZoom = () => {
  setTimeout(() => {
    window.luckysheet.zoom(0.55)
  }, 1000)
}

/** 关闭按钮 */
const close = () => {
  window.luckysheet.destroy()
  emit('callParentMethod')
}

// !!! create luckysheet after mounted
onMounted(() => {
  window.luckysheet.destroy();
  window.luckysheet.create({
    container: 'luckysheet',
    lang: 'zh',
    showinfobar: false,
    hook: hook,
    showtoolbar: true,
    showtoolbarConfig: {
      undoRedo: true, // 撤销重做
      paintFormat: false, // 格式刷
      currencyFormat: false, // 货币格式
      percentageFormat: false, // 百分比格式
      numberDecrease: false, // 减少小数位数
      numberIncrease: false, // 增加小数位数
      moreFormats: false, // 更多格式
      font: true, // 字体
      fontSize: true, // 字号
      bold: true, // 粗体
      italic: false, // 斜体
      strikethrough: false, // 删除线
      underline: false, // 下划线
      textColor: true, // 文字颜色
      fillColor: true, // 单元格颜色
      border: true, // 边框
      mergeCell: true, // 合并单元格
      horizontalAlignMode: true, // 水平对齐
      verticalAlignMode: true, // 垂直对齐
      textWrapMode: true, // 文字换行
      textRotateMode: false, // 文字旋转
      image: false, // 插入图片
      link: false, // 插入链接
      chart: false, // 图表
      postil: false, // 批注
      pivotTable: false, // 数据透视表
      function: false, // 公式
      frozenMode: true, // 冻结方式
      sortAndFilter: true, // 排序和筛选
      conditionalFormat: false, // 条件格式
      dataVerification: false, // 数据验证
      splitColumn: false, // 分列
      screenshot: false, // 截图
      findAndReplace: false, // 查找替换
      protection: false, // 工作表保护
      print: false // 打印
    },
    created: function() {
      console.log('Luckysheet 创建完成');
    },
    mounted: function() {
      console.log('Luckysheet 挂载完成');
      
      // 多次尝试设置冻结，确保生效
      const trySetFrozen = (attempts = 0) => {
        if (attempts >= 5) return; // 最多尝试5次
        
        setTimeout(() => {
          try {
            window.luckysheet.setFrozen({
              type: 'rangeRow',
              range: {
                row_focus: 2,
                column_focus: 0
              }
            });
            
            // 验证是否成功设置
            const config = window.luckysheet.getConfig();
            if (!config.frozen) {
              console.log(`第 ${attempts + 1} 次尝试设置冻结`);
              trySetFrozen(attempts + 1);
            } else {
              console.log('冻结设置成功');
            }
          } catch (error) {
            console.error('设置冻结失败:', error);
            trySetFrozen(attempts + 1);
          }
        }, 500 * (attempts + 1)); // 递增延时
      };
        const oldDialog = document.getElementById('project-selection-dialog')
  if (oldDialog) {
    oldDialog.remove()
  }
      trySetFrozen();
    }
  });

  // 添加 ESC 键监听
  const handleEsc = (e) => {
    if (e.key === 'Escape' && isFullscreen.value) {
      isFullscreen.value = false
      // 给浏览器一点时间来完成DOM更新
      setTimeout(() => {
        window.luckysheet.resize()
      }, 100)
    }
  }
  
  document.addEventListener('keydown', handleEsc)
  initZoom()
})

// onUnmounted(() => {
//   document.removeEventListener('keydown', handleEsc)
// })

const loadData = (_fromPage, _docInstanceid, _data) => {
  fromPage.value = _fromPage;
  docInstanceid.value = _docInstanceid;


  let sheetData = [];
  if (_data) {
    try {
      // 检查数据是否已经是对象
      if (typeof _data === 'object') {
        sheetData = _data;
      } else {
        // 尝试解析 JSON 字符串
        sheetData = JSON.parse(_data);
      }
    } catch (error) {
      console.error('解析数据失败:', error);
      ElMessage.warning('加载数据格式有误');
      // 使用空数组作为默认数据
      sheetData = [];
    }
  }

  
  
  // 确保 sheetData 是数组
  if (Array.isArray(sheetData) && sheetData.length > 0) {
    window.luckysheet.destroy();
    window.luckysheet.create({
      container: 'luckysheet',
      lang: 'zh',
      showinfobar: false,
      data: sheetData,
      hook: hook
    });
  } else {
    // 如果没有数据，创建空表格
    window.luckysheet.destroy();
    window.luckysheet.create({
      container: 'luckysheet',
      lang: 'zh',
      showinfobar: false,
      hook: hook
    });
  }
}

defineExpose({
  loadData // 暴露 loadData 方法
})

// 修改生成排期函数
const generateSchedule = async () => {
  if (!startDate.value || !endDate.value) {
    ElMessage.warning('请选择开始和结束日期');
    return;
  }

  const startTime = performance.now();
  isGenerating.value = true;

  try {
    const dateRow = findDateHeaderRow();
    if (dateRow === -1) {
      throw new Error('未找到"工序＼日期"行');
    }

    const startCol = 3;
    
    // 预计算所有日期信息
    const dateInfos = [];
    let currentDate = new Date(startDate.value);
    const endDateObj = new Date(endDate.value);
    let lastMonth = -1;

    // 一次性计算所有日期信息
    while (currentDate <= endDateObj) {
      const year = currentDate.getFullYear();
      const month = currentDate.getMonth() + 1;
      const date = currentDate.getDate();
      const isMonthStart = lastMonth !== month;
      
      if (isMonthStart) {
        lastMonth = month;
      }

      dateInfos.push({
        date,
        month,
        year,
        isMonthStart,
        monthTitle: isMonthStart ? `${year}年${month}月` : ''
      });

      currentDate.setDate(currentDate.getDate() + 1);
    }

    // 批量设置单元格值
    const updates = [];
    let currentCol = startCol;

    // 收集所有需要更新的单元格
    dateInfos.forEach((info) => {
      // 如果是月初，添加月份标题
      if (info.isMonthStart) {
        updates.push({
          row: dateRow - 1,
          col: currentCol,
          value: info.monthTitle
        });
      }

      // 添加日期
      updates.push({
        row: dateRow,
        col: currentCol,
        value: info.date
      });

      currentCol++;
    });

    // 批量更新单元格
    const batchSize = 50; // 每批处理50个单元格
    for (let i = 0; i < updates.length; i += batchSize) {
      const batch = updates.slice(i, i + batchSize);
      batch.forEach(({ row, col, value }) => {
        window.luckysheet.setCellValue(row, col, value);
      });
      
      // 每批次后给UI一点时间响应
      if (i + batchSize < updates.length) {
        await new Promise(resolve => setTimeout(resolve, 0));
      }
    }

    window.luckysheet.refresh(); // 最后刷新一次

    console.log('总耗时:', Math.round(performance.now() - startTime), 'ms');
    ElMessage.success(`已生成 ${dateInfos.length} 天的排期`);

  } catch (error) {
    console.error('生成排期失败:', error);
    ElMessage.error(error.message || '生成排期失败');
  } finally {
    isGenerating.value = false;
  }
};

// 添加新的函数来获取工序
const getAllProcesses = (groupStartRow) => {
  const sheet = window.luckysheet.getSheetData()
  const processes = []
  const GROUP_SIZE = 11 // 每组的行数
  const PROCESS_COL = 2  // 工序在C列（索引为2）
  
  // 只在当前组内查找工序（从组起始行开始，查找11行）
  for (let r = groupStartRow; r < groupStartRow + GROUP_SIZE; r++) {
    const cell = sheet[r]?.[PROCESS_COL] // 第三列（C列）
    if (cell?.v && typeof cell.v === 'string') {
      processes.push({
        row: r,
        processName: cell.v
      })
      console.log('找到工序:', { 
        row: r, 
        processName: cell.v,
        column: PROCESS_COL 
      })
    }
  }
  
  console.log('当前组内找到的所有工序:', processes)
  return processes
}

// 修改 findMaterialColorBlock 函数
const findMaterialColorBlock = (material, groupStartRow, processName) => {
  console.log('开始查找颜色块:', { material, groupStartRow, processName })
  
  const sheet = window.luckysheet.getSheetData()
  const PROCESS_COL = 2  // 工序在C列（索引为2）
  
  // 获取当前组内的所有工序
  const processes = getAllProcesses(groupStartRow)
  const processRow = processes.find(p => p.processName === processName)?.row
  
  console.log('工序行信息:', {
    processName,
    foundRow: processRow,
    allProcesses: processes
  })

  if (!processRow) {
    console.warn('未找到对应工序行:', processName)
    return null
  }

  // 找到第一个有颜色的单元格（排除白色和默认颜色）
  let colorColumn = -1
  
  // 从左到右查找第一个有颜色的单元格
  for (let c = 3; c < sheet[processRow].length; c++) {
    const colorCell = sheet[processRow][c]
    // 检查是否有背景色，并且不是白色或默认颜色
    if (colorCell?.bg && 
        colorCell.bg !== '#FFFFFF' && 
        colorCell.bg !== '#fff' && 
        colorCell.bg !== 'white' &&
        colorCell.bg.toLowerCase() !== '#ffffff') {
      colorColumn = c
      console.log('找到有效颜色块:', {
        row: processRow,
        column: c,
        backgroundColor: colorCell.bg
      })
      break // 找到第一个就停止
    }
  }

  if (colorColumn === -1) {
    console.warn('未找到有效颜色块:', processName)
    return null
  }

  // 获取该列第二行的日期
  const dateCell = sheet[1][colorColumn]
  console.log('日期单元格:', {
    row: 1,
    column: colorColumn,
    value: dateCell?.v
  })

  if (!dateCell?.v || isNaN(dateCell.v)) {
    console.warn('日期单元格无效:', dateCell)
    return null
  }

  const day = parseInt(dateCell.v)

  // 获取第一行的年月（向左查找最近的年月）
  let yearMonth = null
  for (let i = colorColumn; i >= 0; i--) {
    const headerCell = sheet[0][i]
    if (headerCell?.v && headerCell.v.toString().includes('年')) {
      yearMonth = headerCell.v
      console.log('找到年月:', {
        yearMonth,
        column: i,
        value: headerCell.v
      })
      break
    }
  }

  if (!yearMonth) {
    console.warn('未找到年月信息')
    return null
  }

  // 解析年月
  const yearMatch = yearMonth.match(/(\d{4})年(\d{1,2})月/)
  if (!yearMatch) {
    console.warn('年月格式不正确:', yearMonth)
    return null
  }

  const year = yearMatch[1]
  const month = yearMatch[2].padStart(2, '0')
  const dayStr = day.toString().padStart(2, '0')
  
  const result = {
    monthYear: yearMonth,
    day,
    process: processName,
    formattedDate: `${year}-${month}-${dayStr}`
  }

  console.log('最终日期信息:', result)
  return result
}

// 添加新的函数来查找颜色块和日期
const findColorBlockInGroup = (material, groupStartRow) => {
  const sheet = window.luckysheet.getSheetData()
  const materialCol = 2 // C列

  // 在对应组的制造编号行查找（工程编号后3行）
  const manufactureRow = groupStartRow + 3
  const cell = sheet[manufactureRow][materialCol]
  
  if (cell?.v === material) {
    // 检查该行是否有颜色块
    for (let c = 3; c < sheet[manufactureRow].length; c++) {
      const colorCell = sheet[manufactureRow][c]
      if (colorCell?.bg) { // 有颜色块
        // 获取日期信息
        const monthYear = sheet[0][c]?.v
        const day = sheet[1][c]?.v
        if (monthYear && day) {
          return {
            monthYear,
            day
          }
        }
      }
    }
  }
  
  return null
}

// 修改 fetchPlanDetails 函数
const fetchPlanDetails = async () => {
  try {
    console.log('开始执行 fetchPlanDetails')
    dialogLoading.value = true
    
    // 获取所有组和规格型号
    const result = getAllSpecsFromSheet()
    if ('error' in result) {
      ElMessage.warning(result.error)
      return
    }
    console.log('获取到的组和规格型号:', result)

    // 调用接口获取物料信息
    console.log('准备调用接口...')
    const response = await getProcurementPlansBySpecs(result.specValues)
    console.log('接口返回数据:', response)

    // 处理每个返回的物料
    const processedData = []

    // 对每个组单独处理
    for (const group of result.groups) {
      // 只处理该组规格型号对应的物料
      // const groupMaterials = response.filter(item => item.spec === group.specValue)
      const groupMaterials = response
      console.log('当前组的物料:', {
        groupStartRow: group.startRow,
        spec: group.specValue,
        materials: groupMaterials
      })

      // 在当前组内查找物料的颜色块
      for (const item of groupMaterials) {
        const colorBlockInfo = findMaterialColorBlock(
          item.invName,
          group.startRow,
          item.process
        )
        
        if (colorBlockInfo) {
          const processedItem = {
            spec: group.specValue,
            material: item.invName,
            process: item.process,
            cycleTime: item.cycleTime,
            purchaseDate: calculatePurchaseDate(colorBlockInfo.formattedDate, item.cycleTime),
            requireDate: colorBlockInfo.formattedDate,
            projectNumber: group.projectNumber
          }
          console.log('添加处理后的数据:', {
            ...processedItem,
            groupStartRow: group.startRow
          })
          processedData.push(processedItem)
        }
      }
    }

    console.log('最终处理的数据:', processedData)
    tableData.value = processedData

  } catch (error) {
    console.error('获取生产计划详情失败:', error)
    ElMessage.error('获取生产计划详情失败')
  } finally {
    dialogLoading.value = false
  }
}

// 在组件的methods中添加导出方法
const exportToExcel = () => {
  try {
    // 准备导出数据
    const exportData = tableData.value.map(item => ({
      '工程编号': item.projectNumber || '',
      '规格': item.spec || '',
      '物料': item.material || '',
      '采购日期': item.purchaseDate || '',
      '需求日期': item.requireDate || ''
    }))

    // 创建工作簿
    const wb = XLSX.utils.book_new()
    
    // 创建工作表
    const ws = XLSX.utils.json_to_sheet(exportData, {
      header: ['工程编号', '规格', '物料', '采购日期', '需求日期']
    })

    // 设置列宽
    const colWidths = [
      { wch: 20 }, // 工程编号列宽
      { wch: 20 }, // 规格列宽
      { wch: 20 }, // 物料列宽
      { wch: 15 }, // 采购日期列宽
      { wch: 15 }  // 需求日期列宽
    ]
    ws['!cols'] = colWidths

    // 添加工作表到工作簿
    XLSX.utils.book_append_sheet(wb, ws, '生产计划详情')

    // 生成文件名
    const fileName = `生产计划详情_${new Date().toLocaleDateString()}.xlsx`

    // 导出文件
    XLSX.writeFile(wb, fileName)

    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

// 切换全屏方法
const toggleFullscreen = () => {
  try {
    // 保存当前数据
    const currentSheets = window.luckysheet.getAllSheets()
    const currentConfig = window.luckysheet.getConfig()
    
    // 更新全屏状态
    isFullscreen.value = !isFullscreen.value
    
    // 给浏览器足够的时间来完成DOM更新
    setTimeout(() => {
      try {
        // 确保容器元素存在
        const container = document.getElementById('luckysheet')
        if (!container) {
          console.error('找不到luckysheet容器')
          return
        }

        // 销毁旧实例
        window.luckysheet.destroy()
        
        // 再次确保DOM已更新
        setTimeout(() => {
          // 重新创建实例
          window.luckysheet.create({
            container: 'luckysheet',
            lang: 'zh',
            showinfobar: false,
            data: currentSheets,
            hook: hook,
            showtoolbar: true,
            showtoolbarConfig: {
              undoRedo: true, // 撤销重做
              paintFormat: false, // 格式刷
              currencyFormat: false, // 货币格式
              percentageFormat: false, // 百分比格式
              numberDecrease: false, // 减少小数位数
              numberIncrease: false, // 增加小数位数
              moreFormats: false, // 更多格式
              font: true, // 字体
              fontSize: true, // 字号
              bold: true, // 粗体
              italic: false, // 斜体
              strikethrough: false, // 删除线
              underline: false, // 下划线
              textColor: true, // 文字颜色
              fillColor: true, // 单元格颜色
              border: true, // 边框
              mergeCell: true, // 合并单元格
              horizontalAlignMode: true, // 水平对齐
              verticalAlignMode: true, // 垂直对齐
              textWrapMode: true, // 文字换行
              textRotateMode: false, // 文字旋转
              image: false, // 插入图片
              link: false, // 插入链接
              chart: false, // 图表
              postil: false, // 批注
              pivotTable: false, // 数据透视表
              function: false, // 公式
              frozenMode: true, // 冻结方式
              sortAndFilter: true, // 排序和筛选
              conditionalFormat: false, // 条件格式
              dataVerification: false, // 数据验证
              splitColumn: false, // 分列
              screenshot: false, // 截图
              findAndReplace: false, // 查找替换
              protection: false, // 工作表保护
              print: false // 打印
            },
            // 恢复其他配置
            config: {
              merge: currentConfig.merge || {},
              rowlen: currentConfig.rowlen || {},
              columnlen: currentConfig.columnlen || {},
              rowhidden: currentConfig.rowhidden || {},
              colhidden: currentConfig.colhidden || {},
              borderInfo: currentConfig.borderInfo || []
            }
          })
          
          // 重新设置缩放
          setTimeout(() => {
            window.luckysheet.zoom(0.55)
          }, 100)
        }, 100)
      } catch (error) {
        console.error('重新创建Luckysheet失败:', error)
        ElMessage.error('切换全屏失败')
      }
    }, 200)
  } catch (error) {
    console.error('切换全屏失败:', error)
    ElMessage.error('切换全屏失败')
  }
}

// 更新入库日期的处理函数
const updateStorageDates = async () => {
  try {
    console.log('开始更新入库日期...')
    updating.value = true
    const sheetData = window.luckysheet.getSheetData()
    const GROUP_SIZE = 11 // 每组的行数
    
    console.log('表格数据:', sheetData)
    console.log('总行数:', sheetData.length)
    
    // 遍历入库行的每一列
    for (let c = 1; c < (sheetData[0]?.length || 0); c++) {
      console.log(`\n处理第 ${c} 列...`)
      
      // 遍历每个组
      for (let groupStart = 0; groupStart < sheetData.length; groupStart += GROUP_SIZE) {
        console.log(`\n处理第 ${Math.floor(groupStart / GROUP_SIZE) + 1} 组...`)
        
        // 从每组最后一行开始倒着查找入库行
        const groupEnd = Math.min(groupStart + GROUP_SIZE - 1, sheetData.length - 1)
        let storageRow = -1
        
        // 倒序遍历该组
        for (let r = groupEnd; r >= groupStart; r--) {
          if (sheetData[r]?.[0]?.v?.toString().includes('入库')) {
            storageRow = r
            console.log(`找到入库行: ${r}`)
            break
          }
        }

        if (storageRow === -1) {
          console.log('该组未找到入库行，跳过')
          continue
        }

        const cell = sheetData[storageRow][c]
        console.log(`入库行 ${storageRow} 列 ${c} 的单元格值:`, cell?.v)
        
        // 只处理有数字的单元格
        if (cell?.v && !isNaN(cell.v)) {
          // 获取该列第二行的日期（日）
          const dateCell = sheetData[1][c]
          console.log(`日期单元格值:`, dateCell?.v)
          
          if (dateCell?.v && !isNaN(dateCell.v)) {
            const day = parseInt(dateCell.v)
            console.log(`解析出的日期: ${day}`)
            
            // 获取年月
            let yearMonth = ''
            // 向左查找年月
            for (let i = c; i >= 0; i--) {
              const headerCell = sheetData[0][i]
              if (headerCell?.v?.toString().includes('年')) {
                yearMonth = headerCell.v
                console.log(`找到年月信息: ${yearMonth}`)
                break
              }
            }

            // 解析年月并更新日期
            if (yearMonth) {
              const matches = yearMonth.match(/(\d{4})年(\d{1,2})月/)
              if (matches) {
                const year = matches[1]
                const month = matches[2].padStart(2, '0')
                const dayStr = day.toString().padStart(2, '0')
                const formattedDate = `${year}-${month}-${dayStr}`
                
                console.log(`格式化后的完整日期: ${formattedDate}`)
                
                // 更新该组内入库行的第二列（B列，索引为1）
                window.luckysheet.setCellValue(storageRow, 1, formattedDate)
                console.log(`已更新入库日期: ${formattedDate}`)
                // 找到一个有效日期后就可以跳出当前组的处理
                break
              } else {
                console.log('年月格式不匹配:', yearMonth)
              }
            } else {
              console.log('未找到年月信息')
            }
          } else {
            console.log('日期单元格无效')
          }
        } else {
          console.log('单元格值无效或不是数字')
        }
      }
    }

    window.luckysheet.refresh()
    console.log('入库日期更新完成')
    ElMessage.success('入库日期更新完成')
    
  } catch (error) {
    console.error('更新入库日期失败:', error)
    ElMessage.error('更新入库日期失败')
  } finally {
    updating.value = false
  }
}

// 修改计算台数函数，使其更新标题
const calculateTotalQuantity = async () => {
  try {
    calculating.value = true
    const sheetData = window.luckysheet.getSheetData()
    const GROUP_SIZE = 11 // 每组的行数
    let totalQuantity = 0

    console.log('开始计算总台数...')

    // 遍历每个组
    for (let groupStart = 0; groupStart < sheetData.length; groupStart += GROUP_SIZE) {
      // 在当前组内查找入库行
      let storageRow = -1
      for (let r = groupStart; r < Math.min(groupStart + GROUP_SIZE, sheetData.length); r++) {
        // 检查第三列是否包含"入库"
        const cellValue = sheetData[r]?.[2]?.v?.toString()
        if (cellValue?.includes('入库')) {
          storageRow = r
          console.log(`第 ${Math.floor(groupStart / GROUP_SIZE) + 1} 组找到入库行: ${r}`)
          break
        }
      }

      if (storageRow !== -1) {
        // 在入库行中查找包含数字的单元格，从第四列开始（索引3）
        for (let c = 3; c < (sheetData[storageRow]?.length || 0); c++) {
          const cell = sheetData[storageRow][c]
          if (cell?.v && !isNaN(parseFloat(cell.v))) {
            const quantity = parseFloat(cell.v)
            totalQuantity += quantity
            console.log(`第 ${Math.floor(groupStart / GROUP_SIZE) + 1} 组入库台数: ${quantity}`)
            console.log(`当前累计总台数: ${totalQuantity}`)
            break // 找到第一个数字就停止
          }
        }
      }
    }

    console.log('\n最终总台数:', totalQuantity)
    
    // 找到标题单元格并更新
    const titleCell = findTitleCell();
    if (titleCell) {
      const currentTitle = window.luckysheet.getCellValue(titleCell.row, titleCell.col);
      const newTitle = currentTitle.includes('合计') 
        ? currentTitle.replace(/\(合计:.*台\)/, `(合计: ${totalQuantity}台)`)
        : `${currentTitle} (合计: ${totalQuantity}台)`;
      console.log('更新后的标题:', newTitle)
      window.luckysheet.setCellValue(titleCell.row, titleCell.col, newTitle);
    }
    
  } catch (error) {
    console.error('计算台数失败:', error)
    ElMessage.error('计算台数失败')
  } finally {
    calculating.value = false
  }
}

// 处理项目选择
const handleProjectSelect = (item) => {
  if (currentSelectCallback.value) {
    currentSelectCallback.value(item)
  }
}

// 添加辅助函数用于创建单元格位置标识
const createCellPos = function(n) {
  let ordA = 'A'.charCodeAt(0)
  let ordZ = 'Z'.charCodeAt(0)
  let len = ordZ - ordA + 1
  let s = ''
  
  while (n >= 0) {
    s = String.fromCharCode((n % len) + ordA) + s
    n = Math.floor(n / len) - 1
  }
  
  return s
}
</script>

<style lang="scss" scoped>
.luckysheet-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 120px);
  width: 100%;
  position: relative;
  
  &.is-fullscreen {
    position: fixed;
    top: 0;
    left: 0;
    width: 100vw;
    height: 100vh;
    z-index: 999;
    background: #fff;
  }
}

.toolbar {
  position: absolute;
  top: 3px; /* 调整到工具栏下方 */
  right: 100px; /* 距离右侧边距 */
  z-index: 1000;
}

.fullscreen-btn {
  padding: 8px;
  border-radius: 4px;
  transition: all 0.3s;
  background-color: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  border: 1px solid #dcdfe6;
  color: #606266;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); /* 添加轻微阴影 */
  
  &:hover {
    background-color: #f2f6fc;
    color: #409eff;
  }
  
  &.is-fullscreen {
    background-color: #f2f6fc;
    
    &:hover {
      color: #f56c6c;
    }
  }
  
  .el-icon {
    vertical-align: middle;
  }
}

#luckysheet {
  flex: 1;
  width: 100%;
  height: 100%;
  margin: 0;
  padding: 0;
  position: relative;
}

/* 过渡动画 */
.fullscreen-enter-active,
.fullscreen-leave-active {
  transition: all 0.3s ease;
}

.fullscreen-enter-from,
.fullscreen-leave-to {
  opacity: 0;
  transform: scale(0.9);
}

/* 添加滚动条样式 */
.el-table {
  :deep(.el-scrollbar__wrap) {
    overflow-x: hidden;
  }

  :deep(.el-scrollbar__bar) {
    &.is-vertical {
      width: 8px;
    }
    &.is-horizontal {
      height: 8px;
    }
  }

  :deep(.el-scrollbar__thumb) {
    background-color: #909399;
    opacity: 0.3;
    border-radius: 4px;

    &:hover {
      opacity: 0.5;
    }
  }
}

/* 当数据较多时显示底部渐变效果 */
.el-table::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 20px;
  background: linear-gradient(to top, rgba(255,255,255,0.9), rgba(255,255,255,0));
  pointer-events: none;
}

.update-storage-btn,
.calculate-total-btn {
  margin-left: 8px;
}
</style>
