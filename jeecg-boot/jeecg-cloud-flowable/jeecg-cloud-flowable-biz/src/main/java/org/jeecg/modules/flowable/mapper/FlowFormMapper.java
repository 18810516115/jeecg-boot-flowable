package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.flowable.entity.FlowForm;
import org.jeecg.modules.flowable.entity.FlowFormBinding;

/**
 * @Description: flowForm
 * @Author: jeecg-boot
 * @Date:   2023-06-14
 * @Version: V1.0
 */
public interface FlowFormMapper extends BaseMapper<FlowForm> {
    /**
     * 通过流程定义ID查询表单
     * @param defineId
     * @return
     */
    FlowForm selectByDefineId(String defineId);
}
