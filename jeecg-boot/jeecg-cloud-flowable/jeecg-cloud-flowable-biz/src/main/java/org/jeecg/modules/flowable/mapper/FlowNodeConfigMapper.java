package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.flowable.entity.FlowNodeConfig;

import java.util.List;

/**
 * 审批节点配置 Mapper 接口
 */
@Mapper
public interface FlowNodeConfigMapper extends BaseMapper<FlowNodeConfig> {
    List<FlowNodeConfig> findUserByNodeId(@Param("nodeId") String nodeId, @Param("procDefId") String procDefId);

    List<FlowNodeConfig> findRoleByNodeId(@Param("nodeId") String nodeId, @Param("procDefId") String procDefId);

    List<FlowNodeConfig> findRoleByNodeIdOfType(@Param("nodeId") String nodeId, @Param("procDefId") String procDefId, @Param("type") String type);

    List<FlowNodeConfig> findDepartmentByNodeId(@Param("nodeId") String nodeId, @Param("procDefId") String procDefId);

    List<FlowNodeConfig> findDepartmentManageByNodeId(@Param("nodeId") String nodeId, @Param("procDefId") String procDefId);

    List<FlowNodeConfig> findFormVariableByNodeId(@Param("nodeId") String nodeId, @Param("procDefId") String procDefId);

    List<FlowNodeConfig> findByNodeId(@Param("nodeId") String nodeId);

}
