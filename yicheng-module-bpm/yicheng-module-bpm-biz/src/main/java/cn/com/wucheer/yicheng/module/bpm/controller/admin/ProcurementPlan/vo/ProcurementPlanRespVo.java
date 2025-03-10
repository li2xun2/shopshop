package cn.com.wucheer.yicheng.module.bpm.controller.admin.ProcurementPlan.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
@AllArgsConstructor
public class ProcurementPlanRespVo {


    private String spec;

    private String process;
    private String invName;


    private Double cycleTime;

   
}
