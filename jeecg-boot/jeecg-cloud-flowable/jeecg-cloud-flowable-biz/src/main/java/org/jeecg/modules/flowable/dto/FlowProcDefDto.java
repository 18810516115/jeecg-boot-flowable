package org.jeecg.modules.flowable.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>流程定义<p>
 *
 * @author Tony
 * @date 2021-04-03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "流程定义")
public class FlowProcDefDto implements Serializable {

    @Schema(description = "流程id")
    private String id;

    @Schema(description = "流程名称")
    private String name;

    @Schema(description = "流程key")
    private String processKey;

    @Schema(description = "流程分类")
    private String category;

    @Schema(description = "流程图")
    private String img;

    @Schema(description = "配置说明")
    private String description;

    @Schema(description = "配置表单名称")
    private String formName;

    @Schema(description = "配置表单名称")
    private String formRoute;

    @Schema(description = "配置表单id")
    private String formId;

    @Schema(description = "版本")
    private int version;

    @Schema(description = "是否最新版")
    private Boolean latest;

    @Schema(description = "部署ID")
    private String deploymentId;

    @Schema(description = "流程定义状态: 1:激活 , 2:中止")
    private int suspensionState;

    @Schema(description = "部署时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deploymentTime;

    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}