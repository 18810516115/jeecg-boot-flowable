package org.jeecg.modules.flowable.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecg.common.system.base.entity.JeecgEntity;

/**
 * 审批节点配置实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("flow_node_config")
@Schema(description = "审批节点配置")
public class FlowNodeConfig extends JeecgEntity {

//    @TableId(type = IdType.ASSIGN_UUID)
//    @Schema(description = "ID")
//    private String id;

    @Schema(description = "流程定义Key")
    private String processKey;

    @Schema(description = "流程定义ID（精确关联版本）")
    private String processDefId;

    @Schema(description = "BPMN节点ID")
    private String nodeId;

    @Schema(description = "节点名称")
    private String nodeName;

    @Schema(description = "审批人类型: role/dept_role/user/dept/dept_leader/initiator/initiator_dept_leader/form_variable")
    private String assigneeType;

    @Schema(description = "审批人值")
    private String assigneeValue;

    @Schema(description = "表单字段权限JSON")
    private String formPermission;
}