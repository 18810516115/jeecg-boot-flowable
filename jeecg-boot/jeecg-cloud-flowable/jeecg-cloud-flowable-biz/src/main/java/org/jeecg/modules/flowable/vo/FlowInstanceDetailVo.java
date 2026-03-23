package org.jeecg.modules.flowable.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "流程实例详情VO")
public class FlowInstanceDetailVo {
    @Schema(description = "BPMN XML 内容")
    private String bpmnXml;

    @Schema(description = "已完成节点ID列表")
    private List<String> finishedNodeIds;

    @Schema(description = "当前活动节点ID列表")
    private List<String> activeNodeIds;

    @Schema(description = "审批历史记录")
    private List<FlowApprovalRecordVo> approvalHistory;
}
