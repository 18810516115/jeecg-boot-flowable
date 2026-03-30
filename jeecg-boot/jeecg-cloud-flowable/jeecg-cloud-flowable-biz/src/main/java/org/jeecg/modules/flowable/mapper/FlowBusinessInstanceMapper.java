package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.flowable.entity.FlowBusinessInstance;

import java.util.Map;

/**
 * 流程业务关联 Mapper 接口
 */
@Mapper
public interface FlowBusinessInstanceMapper extends BaseMapper<FlowBusinessInstance> {
    /**
     * 通过流程实例ID查询表单
     * @param processInstanceId
     * @return
     */
    FlowBusinessInstance selectByProcessInstanceId(String processInstanceId);

    /**
     * 通过节点nodeId获取审批人
     * @param tableId
     * @param tableName
     * @return
     */
    FlowBusinessInstance selectByProcessInstanceTableIdAndName(String tableId, String tableName);

    /**
     * 通过节点nodeId获取审批人
     * @param tableId
     * @param tableName
     * @param status
     * @return
     */
    FlowBusinessInstance selectByProcessInstanceTableIdAndNameAndStatus(String tableId, String tableName, Integer status);

    @Select("select * from ${tableName} where id = #{tableId}")
    Map<String,Object> getBusinessData(@Param("tableId") String tableId, @Param("tableName") String tableName);
}
