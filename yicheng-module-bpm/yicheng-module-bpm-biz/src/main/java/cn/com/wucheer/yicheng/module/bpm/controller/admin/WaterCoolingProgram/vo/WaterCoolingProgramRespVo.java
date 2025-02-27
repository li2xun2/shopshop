package cn.com.wucheer.yicheng.module.bpm.controller.admin.WaterCoolingProgram.vo;

import lombok.Data;
import java.time.LocalDate;

import lombok.Data;

@Data
public class WaterCoolingProgramRespVo {
    private String code;              // 项目代码
    private String projectNumber;     // 工程编号
    private String quantity;          // 台数
    private String model;             // 规格型号
    private String manufactureNumber; // 制造编号
    private String orderUnit;         // 订货单位
    private String endUser;           // 最终用户
    private String customerNumber;    // 顾客编号
    private String paintColor;        // 涂装颜色
    private String paintThickness;    // 油漆膜厚
    private String deliveryDate;      // 交货日期
    private String storageDate;       // 入库日期
}

