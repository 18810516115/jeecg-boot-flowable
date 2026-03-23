package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.flowable.entity.FlowableHelloEntity;

/**
 * 测试接口
 */
public interface IFlowableHelloService extends IService<FlowableHelloEntity> {

    String hello();

}
