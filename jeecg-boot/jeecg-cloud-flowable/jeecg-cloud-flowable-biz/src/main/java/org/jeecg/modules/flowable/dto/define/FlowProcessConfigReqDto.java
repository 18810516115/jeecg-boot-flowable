package org.jeecg.modules.flowable.dto.define;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "流程配置传参")
public class FlowProcessConfigReqDto {
    @Schema(description = "流程定义Id")
    private String processDefId;

    @Schema(description = "流程定义Key")
    private String processKey;

    @Schema(description = "部署ID")
    private String deploymentId;

    @Schema(description = "版本号")
    private Integer version;

    @Schema(description = "是否为最新版本：0-否、1-是")
    private Integer latest;

    @Schema(description = "是否启用：0-禁用、1-启用")
    private Integer status;

    @Schema(description = "业务表名")
    private String businessTable;

    @Schema(description = "表单路由路径")
    private String routeName;

    @Schema(description = "流程业务分类（字典值）")
    private String categoryId;

    @Schema(description = "流程描述")
    private String description;
}
