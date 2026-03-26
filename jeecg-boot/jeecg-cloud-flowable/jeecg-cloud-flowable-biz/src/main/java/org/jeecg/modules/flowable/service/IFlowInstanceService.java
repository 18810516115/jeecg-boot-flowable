package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.validation.Valid;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.jeecg.modules.flowable.dto.FlowProcessInstancePageReqDto;
import org.jeecg.modules.flowable.dto.FlowResultDto;
import org.jeecg.modules.flowable.entity.FlowFormBinding;
import org.jeecg.modules.flowable.vo.FlowTaskVo;
import org.jeecg.modules.flowable.vo.instance.BpmApprovalDetailReqVO;
import org.jeecg.modules.flowable.vo.instance.BpmApprovalDetailRespVO;
import org.jeecg.modules.flowable.vo.instance.BpmProcessInstanceBpmnModelViewRespVO;
import org.jeecg.modules.flowable.vo.instance.BpmProcessInstanceCancelReqVO;

import java.util.List;
import java.util.Map;

public interface IFlowInstanceService {
    List<Task> queryListByInstanceId(String instanceId);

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


    /**
     * 获得历史的流程实例
     *
     * @param id 流程实例的编号
     * @return 历史的流程实例
     */
    HistoricProcessInstance getHistoricProcessInstance(String id);

    /**
     * 获得流程实例
     *
     * @param id 流程实例的编号
     * @return 流程实例
     */
    ProcessInstance getProcessInstance(String id);

    /**
     * 发起人取消流程实例
     *
     * @param userId      用户编号
     * @param cancelReqVO 取消信息
     */
    void cancelProcessInstanceByStartUser(String userId, @Valid BpmProcessInstanceCancelReqVO cancelReqVO);

    /**
     * 管理员取消流程实例
     *
     * @param userId      用户编号
     * @param cancelReqVO 取消信息
     */
    void cancelProcessInstanceByAdmin(String userId, BpmProcessInstanceCancelReqVO cancelReqVO);


}
