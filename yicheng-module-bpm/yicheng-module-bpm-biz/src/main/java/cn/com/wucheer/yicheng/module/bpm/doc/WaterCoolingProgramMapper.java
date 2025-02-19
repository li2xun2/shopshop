package cn.com.wucheer.yicheng.module.bpm.doc;

import cn.com.wucheer.yicheng.module.bpm.controller.admin.WaterCoolingProgram.vo.WaterCoolingProgramRespVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WaterCoolingProgramMapper {

    WaterCoolingProgramRespVo getWaterCoolingProgramByCode(@Param("code") String code);
}
