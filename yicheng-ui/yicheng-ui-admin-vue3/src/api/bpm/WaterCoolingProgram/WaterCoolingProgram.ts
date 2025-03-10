import request from '@/config/axios'

// 水冷程序 VO
export interface WaterCoolingProgramVO {
  quantity: string          // 台数
  model: string            // 规格型号
  manufactureNumber: string // 制造编号
  orderUnit: string        // 订货单位
  endUser: string          // 最终用户
  customerNumber: string   // 顾客编号
  paintColor: string       // 涂装颜色
  paintThickness: string   // 油漆膜厚
  deliveryDate: string     // 交货日期
  storageDate: string      // 入库日期
}

// 水冷程序 API
export const WaterCoolingProgramApi = {
  // 根据工程编号获取水冷程序
  getWaterCoolingProgramByCode: async (code: string) => {
    console.log('API函数被调用，工程编号:', code)
    return await request.get({ 
      url: '/bpm/waterCoolingProgram/waterCoolingProgramByCode',
      params: { code }
    })
  },
  getWaterCoolingCodeListProgramByCode: async (code: string)=>{
    return await request.get({ 
      url: '/bpm/waterCoolingProgram/waterCoolingCodeListProgramByCode',
      params: { code }
    })
  },

  // 查询岗位列表
  getProcurementPlansBySpecs: async (specs: string[]) => {
    const response = await request.get({ url: '/bpm/procurementPlan/getProcurementPlansBySpecs', params: { specs } })
    console.log('response', response)
    return response
  }
}