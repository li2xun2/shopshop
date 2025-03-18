package cn.com.wucheer.yicheng.module.bpm.controller.admin.ProcurementPlan;

import cn.com.wucheer.yicheng.framework.common.pojo.CommonResult;
import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.module.bpm.controller.admin.ProcurementPlan.vo.ProcurementPlanRespVo;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import cn.com.wucheer.yicheng.module.bpm.service.ProcurementPlan.ProcurementPlanService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.com.wucheer.yicheng.framework.common.pojo.CommonResult.success;

@RestController
@RequestMapping("/bpm/procurementPlan")
@AllArgsConstructor// 后台管理-采购计划模块的Controller层入口
public class ProcurementPlanController {

    private final ProcurementPlanService procurementPlanService;


    // 采购计划列表
    @GetMapping("/getProcurementPlansBySpecs")
    public CommonResult<List<ProcurementPlanRespVo>> list(@RequestParam Map<String, String> specs) {
        List<String> specs1 = specs.values().stream().toList();
        ArrayList<String> list1 = new ArrayList<>();
        list1.add("123");
        List<ProcurementPlanRespVo> list = procurementPlanService.getProcurementPlans(list1)
                .stream()
                .map(item -> new ProcurementPlanRespVo(
                        (String) item.get("spec"),
                        (String) item.get("process"),
                        (String) item.get("invName"),
                        (item.get("cycleTime")==null?0d:(Double.valueOf(item.get("cycleTime").toString())))
                )).collect(Collectors.toList());
        CommonResult<List<ProcurementPlanRespVo>> procurementPlanRespVoCommonResult = new CommonResult<>();
        procurementPlanRespVoCommonResult.setData(list);
        return procurementPlanRespVoCommonResult;
    }
}










