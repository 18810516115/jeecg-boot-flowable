package org.jeecg.modules.flowable.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
@Schema(description = "发起审批请求")
public class FlowStartDto {
    @NotBlank(message = "业务表名不能为空")
    @Schema(description = "业务表名")
    private String tableName;

    @NotBlank(message = "业务数据主键不能为空")
    @Schema(description = "业务数据主键")
    private String businessKey;

    @Schema(description = "流程变量")
    private Map<String, Object> variables;
}
