package org.jeecg.modules.flowable.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecg.common.system.base.entity.JeecgEntity;

/**
 * 流程表单
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("flow_form_binding")
@Schema(description = "流程表单绑定")
public class FlowFormBinding extends JeecgEntity {
    @Schema(description = "流程部署ID")
    private String deploymentId;

    @Schema(description = "流程定义Key")
    private String processKey;

    @Schema(description = "流程定义ID（冗余，精确关联版本）")
    private String processDefId;

    @Schema(description = "业务表单编码")
    private String formCode;

    @Schema(description = "业务表名")
    private String tableName;

    @Schema(description = "表单路由路径")
    private String formRoute;

    @Schema(description = "绑定说明")
    private String description;
}