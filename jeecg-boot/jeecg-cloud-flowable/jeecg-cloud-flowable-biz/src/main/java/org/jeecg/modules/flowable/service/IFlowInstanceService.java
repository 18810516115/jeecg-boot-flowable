package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.validation.Valid;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.task.api.Task;
import org.jeecg.modules.flowable.dto.FlowProcessInstancePageReqDto;
import org.jeecg.modules.flowable.dto.FlowResultDto;
import org.jeecg.modules.flowable.entity.FlowFormBinding;
import org.jeecg.modules.flowable.vo.FlowTaskVo;

import java.util.List;
import java.util.Map;

public interface IFlowInstanceService {
    /**
     * 激活或挂起流程实例
     *
     * @param state      状态
     * @param instanceId 流程实例ID
     */
    void updateState(Integer state, String instanceId);

    /**
     * 删除流程实例ID
     *
     * @param instanceId   流程实例ID
     * @param deleteReason 删除原因
     */
    void delete(String instanceId, String deleteReason);

    /**
     * 根据实例ID查询历史实例数据
     *
     * @param processInstanceId
     * @return
     */
    HistoricProcessInstance getHistoricProcessInstanceById(String processInstanceId);

    /**
     * 根据流程定义ID启动流程实例
     *
     * @param procDefId 流程定义Id
     * @param variables 流程变量
     * @return
     */
    String startProcessInstanceById(String procDefId, Map<String, Object> variables);

    /**
     * 获得流程实例的分页
     *
     * @param userId    用户编号
     * @param pageReqVO 分页请求
     * @return 流程实例的分页
     */
    Page<HistoricProcessInstance> getProcessInstancePage(Integer pageNo, Integer pageSize, String userId, @Valid FlowProcessInstancePageReqDto pageReqVO);


}
