<template>
  <div
v-if="fromPage=='1' || fromPage == '2'" 
  style="top: 0; margin-bottom:10px; display: flex; justify-content: space-between; align-items: center">
    <div>
      <label for="uploadBtn" class="upload-label">本地上传EXCEL</label>
      <input id="uploadBtn" type="file" @change="loadExcel" accept=".xlsx" class="upload-input" />

      <select v-model="selected" @change="selectExcel" class="template-select" style="margin-left:10px;">
        <option disabled value="">从模版导入</option>
        <option v-for="option in options" :key="option.text" :value="option.value">
          {{ option.text }}
        </option>
      </select>
    </div>
    <div>
      <button @click="downloadExcel" class="upload-label">导出EXCEL</button>
      <button type="button" id="saveDocAndCloseBtn" @click="saveDocAndClose" class="upload-label" style="margin-left:10px;">保存</button>
      <button type="button" id="submmitDocAndCloseBtn" @click="submmitDocAndClose" class="upload-label" style="margin-left:10px;">保存并提交</button>
    </div>
  </div>
  <div id="luckysheet" style="height: 450px;"></div>
  <div v-show="isMaskShow" id="tip">下载中...</div>
</template>

<script setup>
import { ref, onMounted, defineProps,defineEmits, toRefs } from 'vue'
import { exportExcel } from './export'
import LuckyExcel from 'luckyexcel'
import { DocApi } from '@/api/system/doc'
import { useTagsViewStore } from '@/store/modules/tagsView'
import { WaterCoolingProgramApi } from '@/api/bpm/WaterCoolingProgram/WaterCoolingProgram'

import { useUserStore } from '@/store/modules/user'
import { ElMessage } from 'element-plus'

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

const docInstanceid = ref('')

const fromPage = ref('1')//1-创建文档，2-编辑文档，3-查看文档

const isMaskShow = ref(false)
const selected = ref('')
const jsonData = ref({})
const options = ref([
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

// 修改 hook 配置
const getHookConfig = () => ({
  cellUpdateBefore: function (r, c, value, isRefresh) {
    console.log('单元格更新前触发', r, c, value);
    return true;
  },

  cellUpdated: async function (r, c, oldValue, newValue, isRefresh) {
    console.log('cellUpdated 触发 - 行:', r, '列:', c, '新值:', newValue)
    
    const projectRows = findAllProjectNumberRows()
    
    if (projectRows.includes(r) && c === 1) {
        const actualValue = newValue.v || newValue.m || newValue
        console.log('工程编号实际值:', actualValue)
        
        if (!actualValue) {
            console.log('新值为空，不调用API')
            return
        }

        try {
            console.log('开始调用API, 工程编号:', actualValue)
            const response = await WaterCoolingProgramApi.getWaterCoolingProgramByCode(actualValue)
            console.log('API响应:', response)

            if (response && (response.code === 200 || response.customerNumber)) {  // 直接判断是否有数据
                // 如果响应是标准格式，使用 response.data，否则直接使用 response
                const apiData = response.data || response
                console.log('获取到的数据:', apiData)

                const formatDate = (dateString) => {
                    if (!dateString) return '';
                    return dateString.split(' ')[0]; // 只取日期部分
                }

                const fillData = () => {
                    try {
                        const nextProjectRow = getNextProjectRow(r)
                        const availableRows = nextProjectRow - r - 1

                        if (availableRows > 0) {
                            let currentRow = r + 1

                            const dataToFill = [
                                formatNumber(apiData.quantity),  // 格式化数字，去掉小数
                                apiData.model,
                                apiData.manufactureNumber,
                                apiData.orderUnit,
                                apiData.endUser,
                                apiData.customerNumber,
                                apiData.paintColor,
                                apiData.paintThickness,
                                formatDate(apiData.deliveryDate),    // 格式化日期
                                ''      // 格式化日期
                            ]

                            const rowsToFill = Math.min(availableRows, dataToFill.length)
                            for (let i = 0; i < rowsToFill; i++) {
                                window.luckysheet.setCellValue(currentRow + i, 1, dataToFill[i])
                            }
                        }

                        window.luckysheet.refresh()
                    } catch (error) {
                        console.error('填充数据失败:', error)
                    }
                }

                setTimeout(fillData, 100)
            } else {
                console.warn('未获取到有效数据:', response)
            }
        } catch (error) {
            console.error('API 请求失败:', error)
        }
    }
  }
});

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
      hook: getHookConfig()
    })
  })
}
const selectExcel = (evt) => {
  const value = selected.value
  const name = evt.target.options[evt.target.selectedIndex].innerText

  if (value == '') {
    return
  }
  isMaskShow.value = true

  LuckyExcel.transformExcelToLuckyByUrl(value, name, (exportJson, luckysheetfile) => {
    if (exportJson.sheets == null || exportJson.sheets.length == 0) {
      alert('Failed to read the content of the excel file, currently does not support xls files!')
      return
    }
    console.log('exportJson', exportJson)
    jsonData.value = exportJson

    isMaskShow.value = false
    window.luckysheet.destroy()

    window.luckysheet.create({
      container: 'luckysheet',
      lang: 'zh',
      showinfobar: false,
      data: exportJson.sheets,
      title: exportJson.info.name,
      userInfo: exportJson.info.name.creator,
      hook: getHookConfig()
    })
  })
}
/**
 * 导出Excel
 */
const downloadExcel = () => {
  exportExcel(luckysheet.getAllSheets(), '下载')
}

/**
 * 保存文档
 */
const saveDocAndClose = async () => {
  console.info('saveDocAndClose');
  console.info(props.docId);
  console.info(docInstanceid.value);
  console.info(props.processKey);

  try {
    const sheets = window.luckysheet.getAllSheets();
    const _t = props.docTitle;
    const userStore = useUserStore();
    const docData = {
      id: props.docId,
      title: '-' + userStore.user.nickname + '-' + getCurrentDateTime(),
      content: JSON.stringify(sheets),
      createrusername: userStore.user.nickname,
      createuserid: userStore.user.id,
      createTime: new Date().toISOString(),
      processInstanceId: docInstanceid.value,
      processKey: props.processKey
    };

    console.info(docData.id);
    if (docData.id && docData.id != '') {
      const response = await DocApi.updateDoc(docData);
      console.log('response', response);
      if (response || response > 0) {
        ElMessage.success('更新成功');
      }
    } else {
      const response = await DocApi.createDoc(docData);
      console.log('response', response);
      if (response || response > 0) {
        ElMessage.success('保存成功');
      }
    }

    // 关闭当前页签
    close();
  } catch (error) {
    console.error('保存文档失败:', error);
    ElMessage.error('保存失败');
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
  console.info("保存并提交文档")
  console.info(props.processKey)
  try {
    const sheets = window.luckysheet.getAllSheets()
    const _t = props.docTitle
    const userStore = useUserStore()
    const docData = {
      id: props.docId,
      title: '-'+userStore.user.nickname+'-'+getCurrentDateTime(),
      content: JSON.stringify(sheets),
      createrusername: userStore.user.nickname,
      createuserid: userStore.user.id,
      createTime: new Date(),
      processInstanceId: docInstanceid.value,
      processKey: props.processKey
    }
    const response = await DocApi.submmitDoc(docData);
    console.log('response', response)
    if (response || response>0) {
      ElMessage.success('保存并提交成功')
    }
    // 关闭当前页签
    close()
  } catch (error) {
    console.error('保存并提交文档失败:', error)
    ElMessage.error('保存并提交失败')
  }
}

/** 关闭按钮 */
const close = () => {
  window.luckysheet.destroy()
  emit('callParentMethod')
}

// !!! create luckysheet after mounted
onMounted(() => {
  window.luckysheet.destroy()
  window.luckysheet.create({
    container: 'luckysheet',
    lang: 'zh',
    showinfobar: false,
    hook: getHookConfig()
  })
})

const loadData = (_fromPage,_docInstanceid,_data) => {
  fromPage.value = _fromPage
  docInstanceid.value = _docInstanceid
  console.log('docInstanceid',docInstanceid.value)  
  var sheetData = _data ? JSON.parse(_data) : [];
  console.log('sheetData',sheetData.length)
  if(sheetData && sheetData.length > 0){
    window.luckysheet.destroy()
    window.luckysheet.create({
      container: 'luckysheet',
      lang: 'zh',
      showinfobar: false,
      data: sheetData,
      hook: getHookConfig()
    })
  }
}

defineExpose({
  loadData // 暴露 loadData 方法
})

</script>

<style>
@font-face {
  font-family: 'FontAwesome';
  src: 
       url('/static/NotoSansSC-NotoSansSC-Medium.ttf') format('truetype');
  font-weight: normal;
  font-style: normal;
}

#luckysheet {
  margin: 0px;
  padding: 0px;
  /**position: absolute;**/
  width: 100%;
  min-height: 600px;
  left: 0px;
  top: 30px;
  bottom: 0px;
}

#uploadBtn {
  font-size: 16px;
}

#tip {
  position: absolute;
  z-index: 1000000;
  left: 0px;
  top: 0px;
  bottom: 0px;
  right: 0px;
  background: rgba(255, 255, 255, 0.8);
  text-align: center;
  font-size: 40px;
  align-items: center;
  justify-content: center;
  display: flex;
}
.span{
  margin-right: 10px;
  height:32px;
  line-height: 32px;
  color:#606266;
}
.luckysheet-stat-area{
  background: #606266 !important;
}

.upload-label {
  display: inline-block;
  padding: 6px 12px;
  cursor: pointer;
  background-color: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
}

.upload-label:hover {
  color: #409eff;
  border-color: #c6e2ff;
  background-color: #ecf5ff;
}

.upload-input {
  display: none;
}

.template-select {
  height: 32px;  /* 标准按钮高度 */
  padding: 0 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  background-color: #fff;
  cursor: pointer;
  outline: none;
  font-size: 14px;
  color: #606266;
}

.template-select:hover {
  border-color: #409eff;
}

.template-select:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64,158,255,.2);
}

</style>