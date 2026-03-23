package org.jeecg.modules.flowable.api.fallback;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.jeecg.modules.flowable.api.FlowableHelloApi;
import lombok.Setter;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

/**
 * @author JeecgBoot
 */
@Slf4j
@Component
public class FlowableHelloFallback implements FallbackFactory<FlowableHelloApi> {
    @Setter
    private Throwable cause;

    @Override
    public FlowableHelloApi create(Throwable throwable) {
        log.error("微服务接口调用失败： {}", cause);
        return null;
    }

}
