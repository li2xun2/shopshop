package cn.com.wucheer.yicheng.module.bpm.service.waterCoolingProgram;

import cn.com.wucheer.yicheng.module.bpm.controller.admin.WaterCoolingProgram.vo.WaterCoolingProgramRespVo;
import cn.com.wucheer.yicheng.module.bpm.doc.WaterCoolingProgramMapper;
import cn.com.wucheer.yicheng.module.system.enums.DataSource.DataSource;
import cn.com.wucheer.yicheng.module.system.enums.DataSource.DataSourceType;
import cn.com.wucheer.yicheng.module.system.enums.DataSource.JDBCUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@DataSource(value = DataSourceType.SLAVE)
public class WaterCoolingProgramServiceImpl implements WaterCoolingProgramService {

    @Resource
    private WaterCoolingProgramMapper waterCoolingProgramMapper;
     @Resource
     private JDBCUtil jdbcUtil;
    @Override
    public WaterCoolingProgramRespVo getWaterCoolingProgramByCode(String code) {
        String sql = """
        SELECT
            smso.id,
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
        WHERE cp.code = '%s'
        """.formatted(code); // 直接插入 code

        List<Map<String, Object>> result = jdbcUtil.queryDataBySQL(sql);



    // 处理查询结果
        if (result != null && !result.isEmpty()) {
            Map<String, Object> row = result.get(0); // 取第一行数据
            WaterCoolingProgramRespVo respVo = new WaterCoolingProgramRespVo();

            respVo.setQuantity( row.get("quantity").toString()); // ✅ 这样不会报错

            respVo.setModel(String.valueOf(row.get("model")));
            respVo.setManufactureNumber(String.valueOf(row.get("manufactureNumber")));
            respVo.setOrderUnit(String.valueOf(row.get("orderUnit")));
            respVo.setEndUser(String.valueOf(row.get("endUser")));
            respVo.setCustomerNumber(String.valueOf(row.get("customerNumber")));
            respVo.setPaintColor(String.valueOf(row.get("paintColor")));
            respVo.setPaintThickness(String.valueOf(row.get("paintThickness")));
            respVo.setDeliveryDate(String.valueOf(row.get("deliveryDate")));
            respVo.setStorageDate(String.valueOf(row.get("storageDate")));
  return respVo;
        }
        return null; // 查询无结果返回 null
    }

    @Override
    public List<String> waterCoolingIdProgramById(String code) {

        String sql = "SELECT code FROM CBO_Project WHERE code LIKE '%" + code + "%'";

        List<Map<String, Object>> list = jdbcUtil.queryDataBySQL(sql);
        List<String> result = new ArrayList<>();
        for (Map<String, Object> row : list) {
            if (row.containsKey("code")) {
                result.add(String.valueOf(row.get("code")));
            }
        }
        return result;
    }

}
