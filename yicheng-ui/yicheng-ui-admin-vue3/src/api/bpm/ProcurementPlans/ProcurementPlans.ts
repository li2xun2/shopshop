import request from '@/config/axios'

export interface ProcurementPlanRespVo {
  spec: string            // 规格型号
  process: string         // 工序名称
  invName: string         // 物料名称
  cycleTime: number       // 周期时间
}

// 查询岗位列表
export const getProcurementPlansBySpecs =  async (specs: string[]) => {
  const response = await request.get({ url: '/bpm/procurementPlan/getProcurementPlansBySpecs', params: { specs } })
  console.log('response', response)
  return response
}



