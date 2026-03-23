package org.jeecg.modules.flowable.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @Description: actTable
 * @Author: jeecg-boot
 * @Date: 2023-06-14
 * @Version: V1.0
 */
@Data
@TableName("flow_form")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Schema(description = "flowForm")
public class FlowForm {

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "id")
    private String id;
    /**
     * createBy
     */
    @Excel(name = "createBy", width = 15)
    @Schema(description = "createBy")
    private String createBy;
    /**
     * createTime
     */
    @Excel(name = "createTime", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "Asia/Shanghai", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "createTime")
    private Date createTime;
    /**
     * updateBy
     */
    @Excel(name = "updateBy", width = 15)
    @Schema(description = "updateBy")
    private String updateBy;
    /**
     * updateTime
     */
    @Excel(name = "updateTime", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "Asia/Shanghai", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "updateTime")
    private Date updateTime;
    /**
     * sysOrgCode
     */
    @Excel(name = "sysOrgCode", width = 15)
    @Schema(description = "sysOrgCode")
    private String sysOrgCode;
    /**
     * tableName
     */
    @Excel(name = "tableName", width = 15)
    @Schema(description = "tableName")
    private String tableName;
    /**
     * tablePath
     */
    @Excel(name = "tablePath", width = 15)
    @Schema(description = "tablePath")
    private String tablePath;
    /**
     * remark
     */
    @Excel(name = "remark", width = 15)
    @Schema(description = "remark")
    private String remark;

    @Excel(name = "routeType", width = 15)
    @Schema(description = "routeType")
    private Integer routeType;

    /**
     * 所属服务模块
     */
    @TableField(exist = false)
    private String serviceModule;
}
