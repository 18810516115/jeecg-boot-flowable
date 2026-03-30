package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.flowable.entity.FlowForm;
import org.jeecg.modules.flowable.entity.FlowFormBinding;

@Mapper
public interface FlowFormBindingMapper extends BaseMapper<FlowFormBinding> {
    /**
     * 通过流程部署D查询表单
     * @param deployId
     * @return
     */
    FlowFormBinding selectFlowFormBindingByDeployId(String deployId);

    /**
     * 通过流程定义Key查询表单
     * @param processKey
     * @return
     */
    FlowFormBinding selectFlowFormBindingByProcessKey(String processKey);

    /**
     * 通过流程定义ID查询表单
     * @param processDefId
     * @return
     */
    FlowFormBinding selectFlowFormBindingByProcessDefId(String processDefId);
}
