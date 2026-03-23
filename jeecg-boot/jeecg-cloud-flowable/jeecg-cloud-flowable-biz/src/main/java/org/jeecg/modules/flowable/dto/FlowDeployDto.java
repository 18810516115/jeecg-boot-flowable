package org.jeecg.modules.flowable.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "流程部署请求")
public class FlowDeployDto {
    @NotBlank(message = "流程名称不能为空")
    @Schema(description = "流程名称")
    private String name;

    @Schema(description = "流程分类")
    private String category;

    @NotBlank(message = "BPMN XML 不能为空")
    @Schema(description = "BPMN XML 内容")
    private String bpmnXml;

    @Schema(description = "模型Key")
    private String key;

    @Schema(description = "流程描述")
    private String description;
}
