package org.jeecg.modules.flowable.api;
import org.jeecg.modules.flowable.api.fallback.FlowableHelloFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(value = "jeecg-flowable", fallbackFactory = FlowableHelloFallback.class)
public interface FlowableHelloApi {

    /**
     * flowable hello 微服务接口
     * @param
     * @return
     */
    @GetMapping(value = "/flowable/hello")
    String callHello();


}
