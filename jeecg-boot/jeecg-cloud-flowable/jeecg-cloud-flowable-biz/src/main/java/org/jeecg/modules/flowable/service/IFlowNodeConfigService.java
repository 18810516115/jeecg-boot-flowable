package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.common.api.vo.flowable.SysRoleVo;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.flowable.entity.FlowNodeConfig;

import java.util.List;

public interface IFlowNodeConfigService  extends IService<FlowNodeConfig> {
    public void deleteByNodeId(String id, String procDefId);

    public List<LoginUser> findUserByNodeId(String nodeId, String procDefId);

    public List<SysRoleVo> findRoleByNodeIdOfType(String nodeId, String procDefId, String type);

    public List<LoginUser> findUserByRoleIds(List<String> idList);

    public List<LoginUser> findUserDepartmentId(String id);

    public List<LoginUser> findUserDepartmentManageId(String id);

}
