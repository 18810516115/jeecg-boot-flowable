package org.jeecg.modules.flowable.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "审批操作请求")
public class FlowApprovalDto {
    @NotBlank(message = "任务ID不能为空")
    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "审批意见")
    private String comment;

    @Schema(description = "驳回时指定目标节点ID")
    private String targetNodeId;
}
