package org.jeecg.modules.flowable.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.flowable.entity.FlowProcessConfig;
import org.jeecg.modules.flowable.mapper.FlowProcessConfigMapper;
import org.jeecg.modules.flowable.service.IFlowProcessConfigService;
import org.springframework.stereotype.Service;

@Service
public class FlowProcessConfigServiceImpl extends ServiceImpl<FlowProcessConfigMapper, FlowProcessConfig> implements IFlowProcessConfigService {
}
