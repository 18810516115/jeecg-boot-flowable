package org.jeecg.modules.flowable.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.api.vo.flowable.SysRoleVo;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.flowable.entity.FlowNodeConfig;
import org.jeecg.modules.flowable.mapper.FlowNodeConfigMapper;
import org.jeecg.modules.flowable.service.IFlowNodeConfigService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FlowNodeConfigServiceImpl  extends ServiceImpl<FlowNodeConfigMapper, FlowNodeConfig> implements IFlowNodeConfigService {
    @Override
    public void deleteByNodeId(String id, String procDefId) {
        this.remove(new LambdaQueryWrapper<FlowNodeConfig>().eq(FlowNodeConfig::getNodeId,id).eq(FlowNodeConfig::getProcessDefId, procDefId));
    }

    @Override
    public List<LoginUser> findUserByNodeId(String nodeId, String procDefId) {
        List<FlowNodeConfig> nodeConfigList = baseMapper.findUserByNodeId(nodeId, procDefId);
        List<LoginUser> users = new ArrayList<>();
        for(FlowNodeConfig flowNodeConfig: nodeConfigList){
            LoginUser loginUser = new LoginUser();
            users.add(loginUser);
        }
        return users;
    }

    @Override
    public List<SysRoleVo> findRoleByNodeIdOfType(String nodeId, String procDefId, String type) {
        List<FlowNodeConfig> nodeConfigList = baseMapper.findRoleByNodeIdOfType(nodeId, procDefId, type);
        List<SysRoleVo> roles = new ArrayList<>();
        for(FlowNodeConfig flowNodeConfig: nodeConfigList){
            SysRoleVo sysRoleVo = new SysRoleVo();
            roles.add(sysRoleVo);
        }
        return roles;
    }

    @Override
    public List<LoginUser> findUserByRoleIds(List<String> idList) {
        List<LoginUser> users = new ArrayList<>();
        return users;
    }

    @Override
    public List<LoginUser> findUserDepartmentId(String id) {
        List<LoginUser> users = new ArrayList<>();
        return users;
    }

    @Override
    public List<LoginUser> findUserDepartmentManageId(String id) {
        List<LoginUser> users = new ArrayList<>();
        return users;
    }
}
