package cn.com.wucheer.yicheng.module.bpm.controller.admin.WaterCoolingProgram;

import cn.com.wucheer.yicheng.framework.common.pojo.CommonResult;
import cn.com.wucheer.yicheng.module.bpm.controller.admin.WaterCoolingProgram.vo.WaterCoolingProgramRespVo;
import cn.com.wucheer.yicheng.module.bpm.service.waterCoolingProgram.WaterCoolingProgramService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.com.wucheer.yicheng.framework.common.pojo.CommonResult.success;

@RestController
@RequestMapping("/bpm/waterCoolingProgram")
public class WaterCoolingProgramController {

    @Resource
    private WaterCoolingProgramService waterCoolingProgramService;

    @GetMapping("/waterCoolingProgramByCode")
    public CommonResult<WaterCoolingProgramRespVo> getWaterCoolingProgramByCode(@Parameter(description = "工程编号") @RequestParam String code) {
        return success(waterCoolingProgramService.getWaterCoolingProgramByCode(code));
    }

    @GetMapping("/waterCoolingCodeListProgramByCode")
    public CommonResult<List<String>> waterCoolingIdProgramById(@Parameter(description = "工程编号") @RequestParam String code) {
        List<String> strings = waterCoolingProgramService.waterCoolingIdProgramById(code);
        return success(strings);
    }



}
