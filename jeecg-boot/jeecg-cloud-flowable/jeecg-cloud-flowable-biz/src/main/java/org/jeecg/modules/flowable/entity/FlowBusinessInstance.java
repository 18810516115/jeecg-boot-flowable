package org.jeecg.modules.flowable.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecg.common.system.base.entity.JeecgEntity;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 流程业务关联实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("flow_business_instance")
@Schema(description = "流程业务关联")
public class FlowBusinessInstance extends JeecgEntity {

//    @TableId(type = IdType.ASSIGN_UUID)
//    @Schema(description = "ID")
//    private String id;

    @Schema(description = "流程实例ID（草稿状态时可为空）")
    private String processInstanceId;

    @Schema(description = "流程定义Key")
    private String processKey;

    @Schema(description = "流程定义ID（记录发起时使用的版本）")
    private String processDefId;

    @Schema(description = "业务表名")
    private String tableName;

    @Schema(description = "业务数据主键ID")
    private String businessKey;

    @Schema(description = "发起人")
    private String initiator;

    @Schema(description = "发起时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Schema(description = "结束时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @Schema(description = "审批结果状态: 0-未提交审批 1-处理中 2-通过 3-驳回 4-撤回 5-删除")
    private Integer approvalStatus;

    @Schema(description = "流程状态: 0-草稿 1-处理中 2-已结束 3-已撤回")
    private Integer processStatus;
}