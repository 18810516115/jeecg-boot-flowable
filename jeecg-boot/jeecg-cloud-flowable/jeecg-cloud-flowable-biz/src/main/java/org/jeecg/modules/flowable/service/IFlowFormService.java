package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.flowable.dto.BpmFormDO;
import org.jeecg.modules.flowable.entity.FlowForm;
import org.jeecg.modules.flowable.utils.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: actTable
 * @Author: jeecg-boot
 * @Date:   2023-06-14
 * @Version: V1.0
 */
public interface IFlowFormService extends IService<FlowForm> {
    /**
     * 获得动态表单列表
     *
     * @param ids 编号
     * @return 动态表单列表
     */
    List<FlowForm> getFormList(Collection<String> ids);

    /**
     * 获得动态表单 Map
     *
     * @param ids 编号
     * @return 动态表单 Map
     */
    default Map<String, FlowForm> getFormMap(Collection<String> ids) {
        return CollectionUtils.convertMap(this.getFormList(ids), FlowForm::getId);
    }
}
