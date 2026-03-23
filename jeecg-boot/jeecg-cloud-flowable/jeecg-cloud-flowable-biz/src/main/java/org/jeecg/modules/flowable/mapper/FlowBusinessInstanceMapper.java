package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.flowable.entity.FlowBusinessInstance;

/**
 * 流程业务关联 Mapper 接口
 */
@Mapper
public interface FlowBusinessInstanceMapper extends BaseMapper<FlowBusinessInstance> {
}
