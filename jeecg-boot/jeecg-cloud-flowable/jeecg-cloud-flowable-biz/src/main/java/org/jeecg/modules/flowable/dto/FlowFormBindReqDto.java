package org.jeecg.modules.flowable.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "流程表单绑定")
public class FlowFormBindReqDto {
    @NotBlank(message = "流程定义ID不能为空")
    @Schema(description = "流程定义ID")
    private String processDefinitionId;

    @Schema(description = "流程表单ID")
    private String formId;
}
