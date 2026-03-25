package org.jeecg.modules.flowable.vo.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;
import org.jeecg.modules.flowable.vo.base.DeptSimpleBaseVO;
import org.jeecg.modules.flowable.vo.base.UserSimpleBaseVO;
import org.jeecg.modules.flowable.vo.process.BpmProcessDefinitionRespVO;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 流程模型 Response VO")
@Data
@Accessors(chain = true) // 开启链式调用
public class BpmModelRespVO extends BpmModelMetaInfoVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private String id;

    @Schema(description = "流程标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "process_maoxy")
    private String key;

    @Schema(description = "流程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "maoxy")
    private String name;

    @Schema(description = "流程图标", example = "")
    private String icon;

    @Schema(description = "流程分类编号", example = "1")
    private String category;
    @Schema(description = "流程分类名字", example = "请假")
    private String categoryName;

    @Schema(description = "表单名字", example = "请假表单")
    private String formName;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "可发起的用户数组")
    private List<UserSimpleBaseVO> startUsers;

    @Schema(description = "可发起的部门数组")
    private List<DeptSimpleBaseVO> startDepts;

    @Schema(description = "BPMN XML")
    private String bpmnXml;

    /**
     * 最新部署的流程定义
     */
    private BpmProcessDefinitionRespVO processDefinition;

}