package org.jeecg.modules.flowable.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.flowable.entity.FlowableHelloEntity;
import org.jeecg.modules.flowable.mapper.FlowableHelloMapper;
import org.jeecg.modules.flowable.service.IFlowableHelloService;
import org.springframework.stereotype.Service;

/**
 * 测试Service
 */
@Service
public class FlowableHelloServiceImpl extends ServiceImpl<FlowableHelloMapper, FlowableHelloEntity> implements IFlowableHelloService {

    @Override
    public String hello() {
        return "hello ，我是 flowable 微服务节点!";
    }
}
