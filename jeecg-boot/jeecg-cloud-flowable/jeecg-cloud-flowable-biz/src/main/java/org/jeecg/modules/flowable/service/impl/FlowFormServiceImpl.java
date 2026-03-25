package org.jeecg.modules.flowable.service.impl;


import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.flowable.dto.BpmFormDO;
import org.jeecg.modules.flowable.entity.FlowForm;
import org.jeecg.modules.flowable.mapper.FlowDeployMapper;
import org.jeecg.modules.flowable.mapper.FlowFormMapper;
import org.jeecg.modules.flowable.service.IFlowFormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * @Description: actTable
 * @Author: jeecg-boot
 * @Date:   2023-06-14
 * @Version: V1.0
 */
@Service
public class FlowFormServiceImpl extends ServiceImpl<FlowFormMapper, FlowForm> implements IFlowFormService {

    @Autowired
    FlowFormMapper flowFormMapper;

    @Override
    public List<FlowForm> getFormList(Collection<String> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return flowFormMapper.selectByIds(ids);
    }
}
