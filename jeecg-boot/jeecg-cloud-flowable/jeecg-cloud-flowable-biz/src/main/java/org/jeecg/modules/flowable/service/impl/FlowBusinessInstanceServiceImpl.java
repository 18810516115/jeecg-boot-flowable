package org.jeecg.modules.flowable.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.UUIDGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.flowable.constants.ActivitiConstant;
import org.jeecg.modules.flowable.entity.FlowBusinessInstance;
import org.jeecg.modules.flowable.entity.FlowProcessConfig;
import org.jeecg.modules.flowable.mapper.FlowBusinessInstanceMapper;
import org.jeecg.modules.flowable.mapper.FlowProcessConfigMapper;
import org.jeecg.modules.flowable.service.IFlowBusinessInstanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FlowBusinessInstanceServiceImpl  extends ServiceImpl<FlowBusinessInstanceMapper, FlowBusinessInstance> implements IFlowBusinessInstanceService {
    @Override
    public Map<String, Object> getBusinessData(String tableId, String tableName){
        Map<String, Object> businessData = baseMapper.getBusinessData(tableId, tableName);
        if (businessData == null) return null;

        HashMap<String, Object> map = Maps.newHashMap();
        for (String key : businessData.keySet()) {
            String camelName = oConvertUtils.camelName(key);
            map.put(camelName, businessData.get(key));
        }

        return map;
    }
}
