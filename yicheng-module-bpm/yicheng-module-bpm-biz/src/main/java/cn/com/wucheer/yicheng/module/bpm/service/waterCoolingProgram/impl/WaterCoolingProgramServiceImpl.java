package cn.com.wucheer.yicheng.module.bpm.service.waterCoolingProgram.impl;

import cn.com.wucheer.yicheng.module.bpm.controller.admin.WaterCoolingProgram.vo.WaterCoolingProgramRespVo;
import cn.com.wucheer.yicheng.module.bpm.doc.WaterCoolingProgramMapper;
import cn.com.wucheer.yicheng.module.bpm.service.waterCoolingProgram.WaterCoolingProgramService;
import cn.com.wucheer.yicheng.module.system.enums.DataSource.DataSource;
import cn.com.wucheer.yicheng.module.system.enums.DataSource.DataSourceType;
import cn.com.wucheer.yicheng.module.system.enums.DataSource.JDBCUtil;
import com.baomidou.dynamic.datasource.annotation.Slave;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WaterCoolingProgramServiceImpl implements WaterCoolingProgramService {

    @Resource
    private WaterCoolingProgramMapper waterCoolingProgramMapper;
     @Resource
     private JDBCUtil jdbcUtil;


    @Override
    public WaterCoolingProgramRespVo getWaterCoolingProgramByCode(String code) {
        // SQL 查询
//        String sql = """
//        SELECT
//            smso.id,
//           cp.DescFlexField_PrivateDescSeg17 as quantity,
//            cim.SPECS AS model,
//            smso.DescFlexField_PrivateDescSeg17 AS manufactureNumber,
//            ccst.name AS orderUnit,
//            smso.DescFlexField_PrivateDescSeg2 AS endUser,
//            smso.DescFlexField_PrivateDescSeg3 AS customerNumber,
//            smso.DescFlexField_PrivateDescSeg10 AS paintColor,
//            smso.DescFlexField_PrivateDescSeg1 AS paintThickness,
//            sssl.RequireDate AS deliveryDate,
//            sssl.deliverydate AS storageDate
//        FROM SM_SOLine smso
//            LEFT JOIN CBO_Project cp ON cp.id = smso.Project
//            LEFT JOIN SM_SO so ON so.id = smso.id
//            LEFT JOIN CBO_ItemMaster cim ON smso.ItemInfo_ItemID = cim.id
//            LEFT JOIN CBO_CustomerSite ccs ON ccs.id = smso.ShipToSite_CustomerSite
//            LEFT JOIN CBO_CustomerSite_Trl ccst ON ccst.id = ccs.id
//            LEFT JOIN SM_SOShipline sssl ON sssl.soline = smso.id
//        WHERE cp.code = '%s'
//    """.formatted(code);
        
    	/** changed by hanmanyi at 2025-04-24  最终用户/顾客编号/制造编号 改为取自项目主档里的自定义字段11、9和18**/
    	/** 涂装颜色和幽默厚度 改为取自项目主档里的自定义字段5和6**/
        String sql = """
                SELECT
                    smso.id,
                   cp.DescFlexField_PrivateDescSeg17 as quantity,
                    cim.SPECS AS model,
                    cp.DescFlexField_PrivateDescSeg18 AS manufactureNumber,
                    ccst.name AS orderUnit,
                    cp.DescFlexField_PrivateDescSeg11 AS endUser,
                    cp.DescFlexField_PrivateDescSeg9 AS customerNumber,
                    cp.DescFlexField_PrivateDescSeg5 AS paintColor,
                    cp.DescFlexField_PrivateDescSeg6 AS paintThickness,
                    sssl.RequireDate AS deliveryDate,
                    sssl.deliverydate AS storageDate
                FROM SM_SOLine smso
                    LEFT JOIN CBO_Project cp ON cp.id = smso.Project
                    LEFT JOIN SM_SO so ON so.id = smso.so
                    LEFT JOIN CBO_ItemMaster cim ON smso.ItemInfo_ItemID = cim.id
                    LEFT JOIN CBO_CustomerSite ccs ON ccs.id = smso.ShipToSite_CustomerSite
                    LEFT JOIN CBO_CustomerSite_Trl ccst ON ccst.id = ccs.id
                    LEFT JOIN SM_SOShipline sssl ON sssl.soline = smso.id
                WHERE cp.code = '%s'
            """.formatted(code);

        // 执行 SQL 查询
        List<Map<String, Object>> result = jdbcUtil.queryDataBySQL(sql);

        // 无结果直接返回 null
        if (result == null || result.isEmpty()) {
            return null;
        }

        // 取第一行数据并转换
        Map<String, Object> row = result.get(0);
        return mapToWaterCoolingProgram(row);
    }

    /**
     * 将 SQL 查询结果映射到 WaterCoolingProgramRespVo
     */
    private WaterCoolingProgramRespVo mapToWaterCoolingProgram(Map<String, Object> row) {
        WaterCoolingProgramRespVo respVo = new WaterCoolingProgramRespVo();
        respVo.setCode(getString(row, "code"));
        respVo.setQuantity(getString(row, "quantity"));
        respVo.setModel(getString(row, "model"));
        respVo.setManufactureNumber(getString(row, "manufactureNumber"));
        respVo.setOrderUnit(getString(row, "orderUnit"));
        respVo.setEndUser(getString(row, "endUser"));
        respVo.setCustomerNumber(getString(row, "customerNumber"));
        respVo.setPaintColor(getString(row, "paintColor"));
        respVo.setPaintThickness(getString(row, "paintThickness"));
        respVo.setDeliveryDate(getString(row, "deliveryDate"));
        respVo.setStorageDate(getString(row, "storageDate"));

        return respVo;
    }

    /**
     * 处理数据库字段 null 值，避免 `NullPointerException`
     */
    private String getString(Map<String, Object> row, String key) {
        return row.get(key) != null ? row.get(key).toString() : "";
    }


    @Override
    public List<String> waterCoolingIdProgramById(String code) {
        // 查询 CBO_Project 表中匹配的 code
        String sql = "SELECT code FROM CBO_Project WHERE code LIKE '%" + code + "%'";
        List<Map<String, Object>> list = jdbcUtil.queryDataBySQL(sql);

        // 提取 code 列表
        List<String> codes = list.stream()
                .map(row -> String.valueOf(row.get("code")))
                .collect(Collectors.toList());

        if (codes.isEmpty()) {
            return Collections.emptyList(); // 避免无效查询
        }

        // 批量查询 WaterCoolingProgram，减少 SQL 执行次数
        List<WaterCoolingProgramRespVo> validPrograms = getWaterCoolingProgramsByCodes(codes);

        // 提取有效的 code
        Set<String> validCodeSet = validPrograms.stream()
                .map(WaterCoolingProgramRespVo::getCode) // 假设 WaterCoolingProgramRespVo 里有 getCode()
                .collect(Collectors.toSet());
        List<String> collect = codes.stream()
                .filter(validCodeSet::contains)
                .collect(Collectors.toList());
        // 过滤掉无效的 code
        return collect;
    }



    public  List<WaterCoolingProgramRespVo> getWaterCoolingProgramsByCodes(List<String> codes) {
        // 处理 SQL 参数，避免 SQL 注入
        String codeList = codes.stream()
                .map(code -> "'" + code + "'")
                .collect(Collectors.joining(","));

        // 拼接 SQL 语句
        String sql = """
        SELECT
            smso.id,
            cp.code AS code,
            smso.OrderByQtyPU AS quantity,
            cim.SPECS AS model,
            smso.DescFlexField_PrivateDescSeg17 AS manufactureNumber,
            ccst.name AS orderUnit,
            smso.DescFlexField_PrivateDescSeg2 AS endUser,
            smso.DescFlexField_PrivateDescSeg3 AS customerNumber,
            smso.DescFlexField_PrivateDescSeg10 AS paintColor,
            smso.DescFlexField_PrivateDescSeg1 AS paintThickness,
            sssl.RequireDate AS deliveryDate,
            sssl.deliverydate AS storageDate
        FROM SM_SOLine smso
            LEFT JOIN CBO_Project cp ON cp.id = smso.Project
            LEFT JOIN SM_SO so ON so.id = smso.id
            LEFT JOIN CBO_ItemMaster cim ON smso.ItemInfo_ItemID = cim.id
            LEFT JOIN CBO_CustomerSite ccs ON ccs.id = smso.ShipToSite_CustomerSite
            LEFT JOIN CBO_CustomerSite_Trl ccst ON ccst.id = ccs.id
            LEFT JOIN SM_SOShipline sssl ON sssl.soline = smso.id
        WHERE cp.code IN (%s)
    """.formatted(codeList);

        // 执行 SQL 查询
        List<Map<String, Object>> results = jdbcUtil.queryDataBySQL(sql);

        // 转换结果
        return results.stream()
                .map(this::mapToWaterCoolingProgram)
                .collect(Collectors.toList());
    }



}
