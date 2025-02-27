package cn.com.wucheer.yicheng.module.bpm.service.waterCoolingProgram;


import cn.com.wucheer.yicheng.module.bpm.controller.admin.WaterCoolingProgram.vo.WaterCoolingProgramRespVo;
import cn.com.wucheer.yicheng.module.system.enums.DataSource.DataSource;
import cn.com.wucheer.yicheng.module.system.enums.DataSource.DataSourceType;

import java.util.List;

@DataSource(value = DataSourceType.SLAVE)
public interface WaterCoolingProgramService {
    WaterCoolingProgramRespVo getWaterCoolingProgramByCode(String code );

    List<String> waterCoolingIdProgramById(String code);


}
