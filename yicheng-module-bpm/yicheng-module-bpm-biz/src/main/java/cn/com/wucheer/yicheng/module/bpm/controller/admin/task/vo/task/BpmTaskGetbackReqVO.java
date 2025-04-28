package cn.com.wucheer.yicheng.module.bpm.controller.admin.task.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;

@Schema(description = "管理后台 - 撤回流程任务的 Request VO")
@Data
public class BpmTaskGetbackReqVO {

    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotEmpty(message = "任务编号不能为空")
    private String id;
    
    @Schema(description = "退回到的任务 Key", example = "1")
    private String targetTaskDefinitionKey;


    @Schema(description = "退回意见", requiredMode = Schema.RequiredMode.REQUIRED, example = "我就是想撤回")
    @NotEmpty(message = "退回意见不能为空")
    private String reason;

}
