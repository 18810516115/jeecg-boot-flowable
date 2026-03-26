package org.jeecg.modules.flowable.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * <p>流程任务<p>
 *
 * @author Tony
 * @date 2021-04-03
 */
@Data
@Schema(description = "工作流任务相关--请求参数")
public class FlowTaskVo {

    @Schema(description = "任务Id")
    private String taskId;

    @Schema(description = "用户Id")
    private String userId;

    @Schema(description = "任务意见")
    private String comment;

    @Schema(description = "流程实例Id")
    private String instanceId;

    @Schema(description = "节点")
    private String targetKey;

    private String deploymentId;
    @Schema(description = "流程环节定义ID")
    private String defId;

    @Schema(description = "子执行流ID")
    private String currentChildExecutionId;

    @Schema(description = "子执行流是否已执行")
    private Boolean flag;

    @Schema(description = "流程变量信息")
    private Map<String, Object> variables;

    @Schema(description = "审批人")
    private String assignee;

    @Schema(description = "候选人")
    private List<String> candidateUsers;

    @Schema(description = "审批组")
    private List<String> candidateGroups;

    @Schema(description = "下一个网关是否是同意拒绝通用网关")
    private boolean approved; //网关条件是${approved}或${!approved}

    //加签相关数据
    @Schema(description = "加签用户")
    private String addSignUsers;

    @Schema(description = "加签类型")
    private String addSignType; //前加签0，后加签1，多实例加签2

    @Schema(description = "目标活动节点id，当跳转或退回或加签减签时使用")
    private String targetActId;

    @Schema(description = "目标活动节点名称，当跳转或退回或加签减签时使用")
    private String targetActName;
}
