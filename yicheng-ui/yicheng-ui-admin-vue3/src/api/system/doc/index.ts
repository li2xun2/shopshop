import request from '@/config/axios'

// 在线文档 VO
export interface DocVO {
  id: number // ID
  createuserid: number // 创建人ID
  createrusername: string // 创建人名称
  createtime: Date // 创建时间
  content: string // 文档内容
  title: string // 标题
}

// 在线文档 API
export const DocApi = {
  // 查询在线文档分页
  getDocPage: async (params: any) => {
    return await request.get({ url: `/system/doc/page`, params })
  },

  // 查询在线文档详情
  // getDoc: async (id: number) => {
  //  return await request.get({ url: `/system/doc/get?id=` + id })
  //},

  getDoc: async (id: string) => {
    return await request.get({ url: `/system/doc/get?id=` + id })
  },

  // 新增在线文档
  createDoc: async (data: DocVO) => {
    return await request.post({ url: `/system/doc/create`, data })
  },

   // 提交在线文档
   submmitDoc: async (data: DocVO) => {
    return await request.post({ url: `/system/doc/submmit`, data })
  },

  // 修改在线文档
  updateDoc: async (data: DocVO) => {
    return await request.put({ url: `/system/doc/update`, data })
  },

  // 删除在线文档
  deleteDoc: async (id: number) => {
    return await request.delete({ url: `/system/doc/delete?id=` + id })
  },

  // 导出在线文档 Excel
  exportDoc: async (params) => {
    return await request.download({ url: `/system/doc/export-excel`, params })
  },
}

// 获取文档详情
export const getDoc = (id: number) => {
  return request.get<DocVO>({
    url: `/doc/get/${id}`
  })
}
