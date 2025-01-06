package cn.com.wucheer.yicheng.module.system.controller.admin.doc.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 在线文档 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DocRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "9054")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "创建人ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6845")
    @ExcelProperty("创建人ID")
    private Long createuserid;

    @Schema(description = "创建人名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("创建人名称")
    private String createrusername;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createtime;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("标题")
    private String title;
    
    @Schema(description = "内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("内容")
    private String content;

}