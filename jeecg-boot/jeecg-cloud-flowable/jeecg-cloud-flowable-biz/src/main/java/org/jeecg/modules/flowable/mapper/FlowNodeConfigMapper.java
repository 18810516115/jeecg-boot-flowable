package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.flowable.entity.FlowNodeConfig;

/**
 * 审批节点配置 Mapper 接口
 */
@Mapper
public interface FlowNodeConfigMapper extends BaseMapper<FlowNodeConfig> {
}
