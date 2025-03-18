package cn.com.wucheer.yicheng.module.bpm.service.ProcurementPlan.impl;

import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.module.bpm.controller.admin.ProcurementPlan.vo.ProcurementPlanRespVo;
import cn.com.wucheer.yicheng.module.bpm.doc.ProcurementPlanMapper;
import cn.com.wucheer.yicheng.module.bpm.service.ProcurementPlan.ProcurementPlanService;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class ProcurementPlanServiceImpl implements ProcurementPlanService {

    private final ProcurementPlanMapper procurementPlanMapper;

    // 采购计划列表
    @Override
    public List<Map<String, Object>> getProcurementPlans(List<String> specs) {
        List<ProcurementPlanRespVo> procurementPlanRespVos = new LinkedList<>();
//        specs.stream().forEach(spec -> {
//            ProcurementPlanRespVo procurementPlans = procurementPlanMapper.getProcurementPlans(spec);
//            procurementPlanRespVos.add(procurementPlans);
//        });
        if (specs.isEmpty()||specs.size() < 0) { return null; }
        List<Map<String, Object>> procurementPlans = procurementPlanMapper.getProcurementPlans(specs);


         return procurementPlans;
    }

    @Override
    public List<Map<String, Object>> getProcurementPlans(String specs) {
        return List.of();
    }
}
