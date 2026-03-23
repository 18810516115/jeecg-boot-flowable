package org.jeecg.modules.flowable.dto;

import lombok.Data;
import org.flowable.bpmn.model.UserTask;
import org.jeecg.common.api.vo.flowable.SysRoleVo;
import org.jeecg.common.api.vo.flowable.SysUserVo;

import java.io.Serializable;
import java.util.List;

/**
 * 动态人员、组
 * @author Tony
 * @date 2021/4/17 22:59
 */
@Data
public class FlowNextDto implements Serializable {

    /**
     * 审批人类型
     */
    private String type;

    /**
     * 是否需要动态指定任务审批人
     */
    private String dataType;

    /**
     * 流程变量
     */
    private String vars;

    /**
     * 节点对象
     */
    private UserTask userTask;
    /**
     * 待办人员
     */
    private List<SysUserVo> userList;

    private List<SysRoleVo> roleList;

    //会签是否结束标志
    private boolean bmutiInstanceFinish=false;

    //是否串行会签
    private boolean bisSequential;

}
