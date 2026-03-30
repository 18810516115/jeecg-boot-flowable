package org.jeecg.modules.flowable.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.flowable.bpmn.constants.BpmnXMLConstants;
import org.flowable.bpmn.model.*;
import org.flowable.common.engine.api.FlowableObjectNotFoundException;
import org.flowable.common.engine.impl.db.SuspensionState;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.jeecg.common.api.vo.flowable.SysDeptVo;
import org.jeecg.common.api.vo.flowable.SysUserVo;
import org.jeecg.common.constant.enums.SysAnnmentTypeEnum;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.UUIDGenerator;
import org.jeecg.modules.flowable.constants.ActivitiConstant;
import org.jeecg.modules.flowable.constants.BpmnModelConstants;
import org.jeecg.modules.flowable.convert.BpmProcessInstanceConvert;
import org.jeecg.modules.flowable.dto.FlowProcessInstancePageReqDto;
import org.jeecg.modules.flowable.dto.FlowStartDeptRespDTO;
import org.jeecg.modules.flowable.dto.FlowStartUserRespDTO;
import org.jeecg.modules.flowable.entity.FlowBusinessInstance;
import org.jeecg.modules.flowable.entity.FlowProcessConfig;
import org.jeecg.modules.flowable.enums.FlowVariableConstants;
import org.jeecg.modules.flowable.enums.definition.BpmSimpleModelNodeTypeEnum;
import org.jeecg.modules.flowable.enums.task.BpmProcessInstanceStatusEnum;
import org.jeecg.modules.flowable.enums.task.BpmReasonEnum;
import org.jeecg.modules.flowable.enums.task.BpmTaskStatusEnum;
import org.jeecg.modules.flowable.fatory.FlowServiceFactory;
import org.jeecg.modules.flowable.mapper.FlowBusinessInstanceMapper;
import org.jeecg.modules.flowable.mapper.FlowProcessConfigMapper;
import org.jeecg.modules.flowable.service.IFlowDefinitionService;
import org.jeecg.modules.flowable.service.IFlowInstanceService;
import org.jeecg.modules.flowable.service.IFlowTaskService;
import org.jeecg.modules.flowable.utils.*;
import org.jeecg.modules.flowable.vo.instance.*;
import org.jeecg.modules.flowable.vo.model.simple.BpmSimpleModelNodeVO;
import org.jeecg.modules.flowable.vo.task.BpmTaskRespVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

import org.jeecg.modules.flowable.vo.instance.BpmApprovalDetailRespVO.ActivityNodeTask;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.flowable.bpmn.constants.BpmnXMLConstants.*;
import static org.flowable.bpmn.constants.BpmnXMLConstants.ELEMENT_CALL_ACTIVITY;
import static org.jeecg.modules.flowable.constants.BpmnModelConstants.START_USER_NODE_ID;
import static org.jeecg.modules.flowable.utils.BpmnModelUtils.parseNodeType;
import static org.jeecg.modules.flowable.utils.CollectionUtils.*;
import static org.jeecg.modules.flowable.vo.instance.BpmApprovalDetailRespVO.ActivityNode;

/**
 * <p>工作流流程实例管理<p>
 *
 * @author Tony
 * @date 2021-04-03
 */
@Service
@Slf4j
public class FlowInstanceServiceImpl extends FlowServiceFactory implements IFlowInstanceService {
    @Autowired
    private IFlowTaskService flowTaskService;
    @Autowired
    FlowProcessConfigMapper flowProcessConfigMapper;
    @Autowired
    FlowBusinessInstanceMapper flowBusinessInstanceMapper;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private IFlowDefinitionService flowDefinitionService;

    @Override
    public List<Task> queryListByInstanceId(String instanceId) {
        return taskService.createTaskQuery().processInstanceId(instanceId).active().list();
    }

    /**
     * 激活或挂起流程实例
     *
     * @param state      状态
     * @param instanceId 流程实例ID
     */
    @Override
    public void updateState(Integer state, String instanceId) {
        // 激活
        if (state == SuspensionState.ACTIVE.getStateCode()) {
            runtimeService.activateProcessInstanceById(instanceId);
        }
        // 挂起
        if (state == SuspensionState.SUSPENDED.getStateCode()) {
            runtimeService.suspendProcessInstanceById(instanceId);
        }
    }

    /**
     * 删除流程实例ID
     *
     * @param instanceId   流程实例ID
     * @param deleteReason 删除原因
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String instanceId, String deleteReason) {

        // 查询历史数据
        HistoricProcessInstance historicProcessInstance = getHistoricProcessInstanceById(instanceId);
        if (historicProcessInstance.getEndTime() != null) {
            historyService.deleteHistoricProcessInstance(historicProcessInstance.getId());
            return;
        }
        // 删除流程实例
        runtimeService.deleteProcessInstance(instanceId, deleteReason);
        // 删除历史流程实例
        historyService.deleteHistoricProcessInstance(instanceId);
    }

    /**
     * 根据实例ID查询历史实例数据
     *
     * @param processInstanceId
     * @return
     */
    @Override
    public HistoricProcessInstance getHistoricProcessInstanceById(String processInstanceId) {
        HistoricProcessInstance historicProcessInstance =
                historyService.createHistoricProcessInstanceQuery().processInstanceId(processInstanceId).singleResult();
        if (Objects.isNull(historicProcessInstance)) {
            throw new FlowableObjectNotFoundException("流程实例不存在: " + processInstanceId);
        }
        return historicProcessInstance;
    }

    @Override
    @Transactional
    public void bizApply(FlowBusinessInstance businessInstance){
        //业务数据是否存在没结束的流程
        FlowBusinessInstance existBusiness = flowBusinessInstanceMapper.selectByProcessInstanceTableIdAndNameAndStatus(businessInstance.getBusinessKey(), businessInstance.getTableName(), ActivitiConstant.STATUS_FINISH);

        boolean create = true;
        if(existBusiness != null){
            //存在待提交或已取消的流程
            if(ActivitiConstant.RESULT_TO_SUBMIT.equals(existBusiness.getProcessStatus()) || ActivitiConstant.STATUS_CANCELED.equals(existBusiness.getProcessStatus())){
                //查询最新的流程配置数据，发起这条
                FlowProcessConfig process = flowProcessConfigMapper.setByProcessKeyAndStatusAndLatest(businessInstance.getProcessKey(), 1, 1);

                if(process != null && !process.getId().equals(existBusiness.getProcessDefId())){
                    businessInstance.setProcessDefId(process.getId());
                }

                businessInstance = existBusiness;
                create = false;
            }else{
                throw new JeecgBootException("该业务单据已经在审批中，请勿重复申请");
            }
        }
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String username = sysUser.getUsername();
        businessInstance.setInitiator(username);

        if(create){
            businessInstance.setId(UUIDGenerator.generate());
            flowBusinessInstanceMapper.insert(businessInstance);
        }

        //启动流程
//        Map<String, Object> variables = startProcess(businessInstance);
//        String deployId = flowDeployForm.getDeployId();
//        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
//                .parentDeploymentId(deployId).latestVersion().singleResult();
//
//        flowDefinitionService.startProcessInstanceById(processDefinition.getId(), variables);
//
//        businessInstance.setProcessInstanceId(processInstanceId);
//        businessInstance.setApprovalStatus(ActivitiConstant.STATUS_DEALING);
//        businessInstance.setProcessStatus(ActivitiConstant.RESULT_DEALING);
//        businessInstance.setStartTime(new Date());
//        flowBusinessInstanceMapper.updateById(businessInstance);

        //回调，设置业务表状态变为审批中
        //this.bizPostProcess(businessInstance.getProcessKey(), businessInstance.getTableName(), businessInstance.getTableId(), COMMON_AUDIT_STATUS_1);
    };

    @Override
    public Page<HistoricProcessInstance> getProcessInstancePage(Integer pageNo, Integer pageSize, String userId, FlowProcessInstancePageReqDto pageReqVO) {
        // 1. 构建查询条件
        HistoricProcessInstanceQuery processInstanceQuery = historyService.createHistoricProcessInstanceQuery()
                .includeProcessVariables()
                //.processInstanceTenantId(FlowableUtils.getTenantId())
                .orderByProcessInstanceStartTime()
                .desc();

        if (userId != null) { // 【我的流程】菜单时，需要传递该字段
            processInstanceQuery.startedBy(String.valueOf(userId));
        } else if (pageReqVO.getStartUserId() != null) { // 【管理流程】菜单时，才会传递该字段
            processInstanceQuery.startedBy(String.valueOf(pageReqVO.getStartUserId()));
        }
        if (StrUtil.isNotEmpty(pageReqVO.getName())) {
            processInstanceQuery.processInstanceNameLike("%" + pageReqVO.getName() + "%");
        }
        if (StrUtil.isNotEmpty(pageReqVO.getProcessDefinitionKey())) {
            processInstanceQuery.processDefinitionKey(pageReqVO.getProcessDefinitionKey());
        }
        if (StrUtil.isNotEmpty(pageReqVO.getCategory())) {
            processInstanceQuery.processDefinitionCategory(pageReqVO.getCategory());
        }
        if (pageReqVO.getStatus() != null) {
            processInstanceQuery.variableValueEquals(FlowVariableConstants.PROCESS_INSTANCE_VARIABLE_STATUS, pageReqVO.getStatus());
        }

        // 2.1 查询数量
        long processInstanceCount = processInstanceQuery.count();

        // 2.2 查询列表
        int firstResult = (pageNo - 1) * pageSize;
        List<HistoricProcessInstance> processInstanceList = processInstanceQuery.listPage(firstResult, pageSize);

        // 2.3 构建分页结果
        Page<HistoricProcessInstance> page = new Page<>(pageNo, pageSize, processInstanceCount);
        page.setRecords(processInstanceList);
        return page;
    }

    @Override
    public HistoricProcessInstance getHistoricProcessInstance(String id) {
        return historyService.createHistoricProcessInstanceQuery().processInstanceId(id).includeProcessVariables().singleResult();
    }

    @Override
    public void cancelProcessInstanceByStartUser(String userId, @Valid BpmProcessInstanceCancelReqVO cancelReqVO) {
        // 1.1 校验流程实例存在
        ProcessInstance instance = getProcessInstance(cancelReqVO.getId());
        if (instance == null) {
            throw new JeecgBootException("流程取消失败，流程不处于运行中");
        }
        // 1.2 只能取消自己的
        if (!Objects.equals(instance.getStartUserId(), userId)) {
            throw new JeecgBootException("流程取消失败，该流程不是你发起的");
        }

        // 1.4 子流程不允许取消
        if (StrUtil.isNotBlank(instance.getSuperExecutionId())) {
            throw new JeecgBootException("子流程取消失败，子流程不允许取消");
        }

        // 2. 取消流程
        updateProcessInstanceCancel(cancelReqVO.getId(), BpmReasonEnum.CANCEL_PROCESS_INSTANCE_BY_START_USER.format(cancelReqVO.getReason()));
    }

    @Override
    public ProcessInstance getProcessInstance(String id) {
        return runtimeService.createProcessInstanceQuery()
                .includeProcessVariables()
                .processInstanceId(id)
                .singleResult();
    }

    private void updateProcessInstanceCancel(String id, String reason) {
        // 1. 更新流程实例 status
        runtimeService.setVariable(id, FlowVariableConstants.PROCESS_INSTANCE_VARIABLE_STATUS,
                BpmProcessInstanceStatusEnum.CANCEL.getStatus());
        runtimeService.setVariable(id, FlowVariableConstants.PROCESS_INSTANCE_VARIABLE_REASON, reason);

        // 2. 取消所有子流程
        List<ProcessInstance> childProcessInstances = runtimeService.createProcessInstanceQuery()
                .superProcessInstanceId(id).list();
        childProcessInstances.forEach(processInstance -> updateProcessInstanceCancel(
                processInstance.getProcessInstanceId(), BpmReasonEnum.CANCEL_CHILD_PROCESS_INSTANCE_BY_MAIN_PROCESS.getReason()));

        // 3. 结束流程
        flowTaskService.moveTaskToEnd(id, reason);
    }

    @Override
    public void cancelProcessInstanceByAdmin(String userId, BpmProcessInstanceCancelReqVO cancelReqVO) {
        // 1.1 校验流程实例存在
        ProcessInstance instance = getProcessInstance(cancelReqVO.getId());
        if (instance == null) {
            throw new JeecgBootException("流程取消失败，流程不处于运行中");
        }

        // 2. 取消流程
        LoginUser loginUser = sysBaseAPI.getUserById(userId);
        FlowStartUserRespDTO user = new FlowStartUserRespDTO();
        BeanUtil.copyProperties(loginUser, user);
        updateProcessInstanceCancel(cancelReqVO.getId(), BpmReasonEnum.CANCEL_PROCESS_INSTANCE_BY_ADMIN.format(user.getNickname(), cancelReqVO.getReason()));
    }

    private Map<String, Object> startProcess(FlowBusinessInstance businessInstance) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // 启动流程用户
        identityService.setAuthenticatedUserId(loginUser.getUsername());
        // 启动流程 需传入业务表id变量
        Map<String, Object> params = new HashMap<>();
        params.put("tableId", businessInstance.getBusinessKey());
        FlowBusinessInstance act = flowBusinessInstanceMapper.selectById(businessInstance.getId());
        String tableName = act.getTableName();
        String tableId = act.getBusinessKey();
        if (StrUtil.isBlank(tableId) || StrUtil.isBlank(tableName)){
            throw new JeecgBootException("没有业务表单数据");
        }
        //表单数据写入
        Map<String, Object> businessData = flowBusinessInstanceMapper.getBusinessData(tableId, tableName);
        for (String key : businessData.keySet()) {
            params.put(key,businessData.get(key));
        }

        return params;
    }
}
