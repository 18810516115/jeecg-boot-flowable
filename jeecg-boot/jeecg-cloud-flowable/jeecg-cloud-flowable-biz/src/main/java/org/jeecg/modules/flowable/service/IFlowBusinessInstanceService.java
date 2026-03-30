package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.flowable.entity.FlowBusinessInstance;

import java.util.Map;

public interface IFlowBusinessInstanceService extends IService<FlowBusinessInstance> {
    /**
     * 获取业务表单数据并驼峰转换
     * */
    public Map<String, Object> getBusinessData(String tableId, String tableName);
}
