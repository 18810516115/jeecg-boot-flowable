package org.jeecg.modules.flowable.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "流程部署结果")
public class FlowDeployResultDto {
    @Schema(description = "部署ID")
    private String deploymentId;

    @Schema(description = "流程定义ID")
    private String processDefinitionId;
}
