package cn.com.wucheer.yicheng.module.system.controller.admin.doc.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 在线文档新增/修改 Request VO")
@Data
public class DocSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "9054")
    private Long id;

    @Schema(description = "创建人ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6845")
    @NotNull(message = "创建人ID不能为空")
    private Long createuserid;

    @Schema(description = "创建人名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "创建人名称不能为空")
    private String createrusername;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "创建时间不能为空")
    private LocalDateTime createTime;

    @Schema(description = "文档内容")
    private String content;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "标题不能为空")
    private String title;
    
    @Schema(description = "发起人自选审批人 Map", example = "{taskKey1: [1, 2]}")
    private Map<String, List<Long>> startUserSelectAssignees;
    
    @Schema(description = "状态", example = "1")
    private Integer status; // 参见 BpmProcessInstanceResultEnum 枚举
    
    @Schema(description = "流程编号", example = "1")
    private String processInstanceId;
    
    @Schema(description = "流程标识", example = "1")
    private String processKey;

}