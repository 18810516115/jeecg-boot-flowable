package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.flowable.entity.FlowDeployForm;
import org.jeecg.modules.flowable.entity.FlowForm;

/**
 * @Description: 流程实例关联表单
 * @Author: maoxy
 * @Date:   2022-04-11
 * @Version: V1.0
 */
public interface FlowDeployFormMapper extends BaseMapper<FlowDeployForm> {

    /**
     * 查询流程挂着的表单
     * @param deployId
     * @return
     */
    FlowForm selectFlowDeployFormByDeployId(String deployId);

}