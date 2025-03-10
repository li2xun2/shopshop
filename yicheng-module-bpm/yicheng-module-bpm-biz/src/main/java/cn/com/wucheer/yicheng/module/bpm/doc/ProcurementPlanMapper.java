package cn.com.wucheer.yicheng.module.bpm.doc;

import cn.com.wucheer.yicheng.framework.mybatis.core.mapper.BaseMapperX;
import cn.com.wucheer.yicheng.module.bpm.controller.admin.ProcurementPlan.vo.ProcurementPlanRespVo;
import cn.com.wucheer.yicheng.module.system.enums.DataSource.DataSource;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
@DS("xinsheng")
public interface ProcurementPlanMapper  {



    List<Map<String, Object>> getProcurementPlans(@Param("specs") List<String> specs);



}
