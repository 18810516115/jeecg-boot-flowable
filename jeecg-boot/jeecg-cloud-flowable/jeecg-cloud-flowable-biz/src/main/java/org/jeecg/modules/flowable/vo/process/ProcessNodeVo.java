package org.jeecg.modules.flowable.vo.process;

import lombok.Data;
import org.jeecg.common.api.vo.flowable.SysDeptVo;
import org.jeecg.common.api.vo.flowable.SysRoleVo;
import org.jeecg.common.system.vo.LoginUser;
import java.util.List;

/*节点*/
@Data
public class ProcessNodeVo {

    /**节点id*/
    private String id;
    /**流程定义id*/
    private String procDefId;
    /**节点名*/
    private String title;
    /**节点类型 0开始 1用户任务 2结束 3排他网关 4并行网关*/
    private Integer type;
    /**关联角色*/
    private List<SysRoleVo> roles;
    /**关联用户*/
    private List<LoginUser> users;
    /**关联部门*/
    private List<SysDeptVo> departments;
    /**关联部门负责人**/
    private List<SysDeptVo> departmentManages;
    /**表单变量**/
    private String formVariables;
    /**选操作人的部门负责人*/
    private Boolean chooseDepHeader = false;
    /**选操作人*/
    private Boolean chooseSponsor = false;
    /**节点展开 前端所需*/
    private Boolean expand = true;

    /**根据发起人部门确定角色人员*/
    private Boolean bySponsorDept = false;

    /**根据发起人事业部确定角色人员*/
    private Boolean bySponsorDivision = false;
}
