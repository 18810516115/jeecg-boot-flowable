package org.jeecg.modules.flowable.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.flowable.dto.FlowProcDefDto;
import java.util.List;

public interface FlowDeployMapper {
    /**
     * 流程定义列表（所有）
     * @param name
     * @return
     */
    IPage<FlowProcDefDto> queryPage(Page<FlowProcDefDto> page, String name);

    /**
     * 流程定义列表（激活）
     * @param name
     * @return
     */
    IPage<FlowProcDefDto> queryPublishPage(Page<FlowProcDefDto> page, String name);
}
