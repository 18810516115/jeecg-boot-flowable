package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.flowable.entity.FlowProcessConfig;

/**
 * 流程定义配置 Mapper 接口
 */
@Mapper
public interface FlowProcessConfigMapper extends BaseMapper<FlowProcessConfig> {
}