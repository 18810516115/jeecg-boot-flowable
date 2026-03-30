package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.flowable.entity.FlowProcessConfig;

import java.util.List;

/**
 * 流程定义配置 Mapper 接口
 */
@Mapper
public interface FlowProcessConfigMapper extends BaseMapper<FlowProcessConfig> {
    /**
     * 通过key设置所有版本为旧
     * @param processKey
     */
    public void setAllOldByProcessKey(String processKey);

    /**
     * 通过key设置所有版本为旧
     * @param processKey
     * @param status
     * @param latest
     */
    public FlowProcessConfig setByProcessKeyAndStatusAndLatest(String processKey, Integer status, Integer latest);
}