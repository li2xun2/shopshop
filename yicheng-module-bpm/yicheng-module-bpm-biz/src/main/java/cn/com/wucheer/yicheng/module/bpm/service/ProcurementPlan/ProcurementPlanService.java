package cn.com.wucheer.yicheng.module.bpm.service.ProcurementPlan;

import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.module.bpm.controller.admin.ProcurementPlan.vo.ProcurementPlanRespVo;

import java.util.List;
import java.util.Map;

public interface ProcurementPlanService {
    List<Map<String, Object>> getProcurementPlans(List<String> specs);
    List<Map<String, Object>> getProcurementPlans(String specs);
}
