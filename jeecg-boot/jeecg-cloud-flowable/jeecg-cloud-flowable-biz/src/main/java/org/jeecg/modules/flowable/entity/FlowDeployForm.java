package org.jeecg.modules.flowable.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 流程实例关联表单
 * @Author: maoxy
 * @Date:   2022-04-11
 * @Version: V1.0
 */
@Data
@TableName("flow_deploy_form")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "流程实例关联表单")
public class FlowDeployForm implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
    /**表单主键*/
    @Excel(name = "表单主键", width = 15)
    @Schema(description = "表单主键")
    private java.lang.String formId;
    /**流程实例主键*/
    @Excel(name = "流程实例主键", width = 15)
    @Schema(description = "流程实例主键")
    private java.lang.String deployId;
    /**流程实例节点主键*/
    @Excel(name = "流程实例节点主键", width = 15)
    @Schema(description = "流程实例节点主键")
    private java.lang.String nodeKey;
    /**流程实例节点名称*/
    @Excel(name = "流程实例节点名称", width = 15)
    @Schema(description = "流程实例节点名称")
    private java.lang.String nodeName;
    /**流程实例节点名称*/
    @Excel(name = "流程实例节点form标志", width = 15)
    @Schema(description = "流程实例节点form标志")
    private java.lang.String formFlag;
    /**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
    /**创建日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private java.util.Date createTime;
    /**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
    /**更新日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private java.util.Date updateTime;
    /**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
}
