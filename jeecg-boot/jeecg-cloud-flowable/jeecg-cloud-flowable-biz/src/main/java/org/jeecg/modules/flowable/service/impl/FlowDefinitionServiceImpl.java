package org.jeecg.modules.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.flowable.bpmn.model.*;
import org.flowable.bpmn.model.Process;
import org.flowable.common.engine.impl.db.SuspensionState;
import org.flowable.common.engine.impl.persistence.entity.EntityManager;
import org.flowable.engine.impl.RepositoryServiceImpl;
import org.flowable.engine.impl.persistence.entity.ProcessDefinitionEntity;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.image.impl.DefaultProcessDiagramGenerator;
import org.flowable.task.api.Task;
import org.jeecg.common.api.FlowableAPI;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.api.vo.flowable.SysRoleVo;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.api.vo.flowable.SysUserVo;
import org.jeecg.modules.flowable.constants.BpmnModelConstants;
import org.jeecg.modules.flowable.constants.ProcessConstants;
import org.jeecg.modules.flowable.dto.*;
import org.jeecg.modules.flowable.dto.define.FlowProcessConfigReqDto;
import org.jeecg.modules.flowable.dto.define.NodeUserReqDto;
import org.jeecg.modules.flowable.entity.*;
import org.jeecg.modules.flowable.enums.FlowComment;
import org.jeecg.modules.flowable.fatory.FlowServiceFactory;
import org.jeecg.modules.flowable.mapper.*;
import org.jeecg.modules.flowable.service.IFlowDefinitionService;
import org.jeecg.modules.flowable.service.IFlowNodeConfigService;
import org.jeecg.modules.flowable.service.IFlowTaskService;
import org.jeecg.modules.flowable.utils.FindNextNodeUtil;
import org.jeecg.modules.flowable.utils.FlowableUtils;
import org.jeecg.modules.flowable.vo.model.BpmModelMetaInfoVO;
import org.jeecg.modules.flowable.vo.process.ProcessNodeVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import static java.util.Collections.emptyList;
import static org.jeecg.modules.flowable.utils.CollectionUtils.addIfNotNull;

/**
 * 流程定义管理服务实现
 */
@Slf4j
@Service
public class FlowDefinitionServiceImpl extends FlowServiceFactory implements IFlowDefinitionService {
    @Autowired
    FlowFormMapper flowFormMapper;
    @Autowired
    FlowFormBindingMapper flowFormBindingMapper;
    @Autowired
    FlowBusinessInstanceMapper flowBusinessInstanceMapper;
    @Autowired
    FlowDeployMapper flowDeployMapper;
    @Autowired
    private FlowableAPI flowSystemService;
    @Autowired
    IFlowTaskService flowTaskService;
    @Autowired
    FlowProcessConfigMapper flowProcessConfigMapper;
    @Autowired
    IFlowNodeConfigService flowNodeConfigService;

    private static final String BPMN_FILE_SUFFIX = ".bpmn";

    @Override
    public Page<FlowProcDefDto> list(Integer pageNo, Integer pageSize, FlowProcDefDto flowProcDefDto) {
        ProcessDefinitionQuery query = repositoryService.createProcessDefinitionQuery()
                .orderByProcessDefinitionKey().asc()
                .orderByProcessDefinitionVersion().desc()
                .orderByDeploymentId().desc();

        // 可选名称模糊查询
        if (StrUtil.isNotBlank(flowProcDefDto.getName())){
            query.processDefinitionNameLike("%"+flowProcDefDto.getName()+"%");
        }
        if (StrUtil.isNotBlank(flowProcDefDto.getCategory())){
            query.processDefinitionCategory(flowProcDefDto.getCategory());
        }
        if (flowProcDefDto.getSuspensionState() == SuspensionState.ACTIVE.getStateCode()){
            query.active();
        }
        else if (flowProcDefDto.getSuspensionState() == SuspensionState.SUSPENDED.getStateCode()){
            query.suspended();
        }

        // 获取总数
        long total = query.count();

        // 分页查询
        int firstResult = (pageNo - 1) * pageSize;
        List<ProcessDefinition> definitions = query.listPage(firstResult, pageSize);

        // 转换为 VO
        List<FlowProcDefDto> voList = definitions.stream().map(processDefinition -> {
            String deploymentId = processDefinition.getDeploymentId();
            Deployment deployment = repositoryService.createDeploymentQuery().deploymentId(deploymentId).singleResult();
            FlowProcDefDto reProcDef = new FlowProcDefDto();
            BeanUtils.copyProperties(processDefinition, reProcDef);
            reProcDef.setProcessKey(processDefinition.getKey());
            // 流程定义时间
            reProcDef.setDeploymentTime(deployment.getDeploymentTime());

            FlowFormBinding flowFormBinding = flowFormBindingMapper.selectFlowFormBindingByProcessDefId(processDefinition.getId());
            if (Objects.nonNull(flowFormBinding)) {
                reProcDef.setFormName(flowFormBinding.getTableName());
                reProcDef.setFormId(flowFormBinding.getFormCode());
                reProcDef.setFormRoute(flowFormBinding.getFormRoute());
            }
            return reProcDef;
        }).collect(Collectors.toList());

        // 构建分页结果
        Page<FlowProcDefDto> page = new Page<>(pageNo, pageSize, total);
        page.setRecords(voList);
        return page;
    }

    @Override
    public IPage<FlowProcDefDto> queryPage(Page<FlowProcDefDto> page, String name){
        IPage<FlowProcDefDto> pageList = flowDeployMapper.queryPage(page, name);
        return pageList;
    };

    @Override
    public IPage<FlowProcDefDto> queryPublishPage(Page<FlowProcDefDto> page, String name){
        IPage<FlowProcDefDto> pageList = flowDeployMapper.queryPublishPage(page, name);
        List<FlowProcDefDto> records = pageList.getRecords();
        for (FlowProcDefDto flowProcDefDto: records){
            FlowForm flowForm = flowFormMapper.selectByDefineId(flowProcDefDto.getId());
            if(!Objects.isNull(flowForm)) {
                flowProcDefDto.setFormId(flowForm.getId());
            }
        }
        return pageList;
    };

    @Override
    public String saveBpmnModel(FlowDeployDto dto){
        InputStream in = null;
        BpmnModel bpmnModel = FlowableUtils.getBpmnModel(dto.getBpmnXml());
        if (ObjectUtil.isEmpty(bpmnModel)) {
            throw new RuntimeException("获取模型设计失败！");
        }
        // 获取开始节点
        StartEvent startEvent = FlowableUtils.getStartEvent(bpmnModel);
        if (ObjectUtil.isNull(startEvent)) {
            throw new JeecgBootException("开始节点不存在，请检查流程设计是否有误！");
        }
        //查看开始节点的后一个任务节点出口
        List<SequenceFlow> outgoingFlows = startEvent.getOutgoingFlows();
        if(Objects.isNull(outgoingFlows)) {
            throw new JeecgBootException("导入失败，流程配置错误！");
        }
        //遍历返回下一个节点信息
        for (SequenceFlow outgoingFlow : outgoingFlows) {
            //类型自己判断（获取下个节点是任务节点）
            FlowElement targetFlowElement = outgoingFlow.getTargetFlowElement();
            //下个是节点
            if(targetFlowElement instanceof UserTask){// 下个出口是用户任务，而且是要发起人节点才让保存
//                if(StringUtils.equals(((UserTask) targetFlowElement).getAssignee(), "${INITIATOR}"))
//                {
//                    break;
//                }
//                else {
//                    throw new JeecgBootException("导入失败，流程第一个用户任务节点必须是发起人节点");
//                }

                //写入信息到审核节点设置表
            }
        }
        try {
            in = new ByteArrayInputStream(dto.getBpmnXml().getBytes(StandardCharsets.UTF_8));
            String deployId = importFile(dto, in);
        } catch (Exception e) {
            throw new JeecgBootException(e.getMessage());
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (IOException e) {
                log.error("关闭输入流出错", e);
            }
        }
        return "导入成功";
    };

    /**
     * 导入流程文件
     *
     * @param dto
     * @param in
     */
    @Override
    public String importFile(FlowDeployDto dto, InputStream in) {
        Deployment deploy = repositoryService.createDeployment()
                .addInputStream(dto.getName() + BPMN_FILE_SUFFIX, in)
                .name(dto.getName())
                .category(dto.getCategory())
                .key(dto.getKey())
                .deploy();
        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery().deploymentId(deploy.getId()).singleResult();
        repositoryService.setProcessDefinitionCategory(definition.getId(), dto.getCategory());
        return deploy.getId();

    }

    @Override
    public String getBpmnXml(String definitionId) {
        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(definitionId)
                .singleResult();
        if (definition == null) {
            throw new JeecgBootException("流程定义不存在");
        }

        try (InputStream inputStream = repositoryService.getProcessModel(definitionId)) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("获取 BPMN XML 失败, definitionId={}", definitionId, e);
            throw new JeecgBootException("获取 BPMN XML 失败");
        }
    }

    @Override
    public void suspend(String definitionId) {
        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(definitionId)
                .singleResult();
        if (definition == null) {
            throw new JeecgBootException("流程定义不存在");
        }
        repositoryService.suspendProcessDefinitionById(definitionId);
    }

    @Override
    public void activate(String definitionId) {
        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(definitionId)
                .singleResult();
        if (definition == null) {
            throw new JeecgBootException("流程定义不存在");
        }
        repositoryService.activateProcessDefinitionById(definitionId);
    }

    @Override
    public void delete(String deploymentId) {
        // 查询该部署下的流程定义
        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery()
                .deploymentId(deploymentId)
                .singleResult();
        if (definition == null) {
            throw new JeecgBootException("流程定义不存在");
        }

        // 检查是否存在运行中的流程实例
        long runningCount = runtimeService.createProcessInstanceQuery()
                .processDefinitionId(definition.getId())
                .count();
        if (runningCount > 0) {
            throw new JeecgBootException("存在 " + runningCount + " 个运行中的流程实例，无法删除");
        }

        // 级联删除部署（包含流程定义、历史数据）
        repositoryService.deleteDeployment(deploymentId, true);
    }

    /**
     * 读取xml
     *
     * @param deployId
     * @return
     */
    @Override
    public InputStream readImage(String deployId) {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().deploymentId(deployId).singleResult();
        //获得图片流
        DefaultProcessDiagramGenerator diagramGenerator = new DefaultProcessDiagramGenerator();
        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinition.getId());
        //输出为图片
        return diagramGenerator.generateDiagram(
                bpmnModel,
                "png",
                Collections.emptyList(),
                Collections.emptyList(),
                "宋体",
                "宋体",
                "宋体",
                null,
                1.0,
                false);
    }

    @Override
    public String startProcessInstanceById(String procDefId, Map<String, Object> variables){
        if (null == variables){
            variables = new HashMap<>();
        }

        try {
            ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                    .processDefinitionId(procDefId)
                    .latestVersion().singleResult();
            if (Objects.nonNull(processDefinition) && processDefinition.isSuspended()) {
                throw new JeecgBootException("流程已被挂起,请先激活流程");
            }
            // 设置流程发起人Id到流程中
            SysUserVo sysUserVo = flowSystemService.getLoginUser();
            identityService.setAuthenticatedUserId(sysUserVo.getUsername());
            variables.put(ProcessConstants.PROCESS_INITIATOR, sysUserVo.getUsername());

            Map<String, Object> variablesnew = variables;
            Map<String, Object> usermap = new HashMap<String, Object>();
            List<String> userlist = new ArrayList<String>();
            boolean bparallelGateway = false;
            boolean bapprovedEG = false;
            //获取下个节点信息
            getNextFlowInfo(processDefinition, variablesnew, usermap, variables, userlist);
            //取出两个特殊的变量
            if(variablesnew.containsKey("bparallelGateway")) {//并行网关
                bparallelGateway = (boolean) variablesnew.get("bparallelGateway");
                variablesnew.remove("bparallelGateway");
            }
            if(variablesnew.containsKey("bapprovedEG")) {//通用拒绝同意排它网关
                bapprovedEG = (boolean) variablesnew.get("bapprovedEG");
                variablesnew.remove("bapprovedEG");
            }

            // 流程发起时 跳过发起人节点
            ProcessInstance processInstance = runtimeService.startProcessInstanceById(procDefId, variables);
            setNextAssignee(processInstance, usermap, userlist, sysUserVo, variables, bparallelGateway, bapprovedEG);
            return processInstance.getId();
        } catch (Exception e) {
            e.printStackTrace();
            throw new JeecgBootException("流程启动错误");
        }
    };

    @Override
    public String startProcessInstanceByKey(String procDefKey, Map<String, Object> variables){
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(procDefKey)
                .latestVersion().singleResult();
        return startProcessInstanceById(processDefinition.getId(),variables);
    };

    @Override
    public String startProcessInstanceById(String procDefId, String businessId, Map<String, Object> variables){
        if (null == variables){
            variables = new HashMap<>();
        }

        try {
            ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                    .processDefinitionId(procDefId)
                    .latestVersion().singleResult();
            if (Objects.nonNull(processDefinition) && processDefinition.isSuspended()) {
                throw new JeecgBootException("流程已被挂起,请先激活流程");
            }
            // 设置流程发起人Id到流程中
            SysUserVo sysUserVo = flowSystemService.getLoginUser();
            identityService.setAuthenticatedUserId(sysUserVo.getUsername());
            variables.put(ProcessConstants.PROCESS_INITIATOR, sysUserVo.getUsername());
            variables.put("tableId", businessId);

            Map<String, Object> variablesnew = variables;
            Map<String, Object> usermap = new HashMap<String, Object>();
            List<String> userlist = new ArrayList<String>();
            boolean bparallelGateway = false;
            boolean bapprovedEG = false;
            //获取下个节点信息
            getNextFlowInfo(processDefinition, variablesnew, usermap, variables, userlist);
            //取出两个特殊的变量
            if(variablesnew.containsKey("bparallelGateway")) {//并行网关
                bparallelGateway = (boolean) variablesnew.get("bparallelGateway");
                variablesnew.remove("bparallelGateway");
            }
            if(variablesnew.containsKey("bapprovedEG")) {//通用拒绝同意排它网关
                bapprovedEG = (boolean) variablesnew.get("bapprovedEG");
                variablesnew.remove("bapprovedEG");
            }

            // 流程发起时 跳过发起人节点
            ProcessInstance processInstance = runtimeService.startProcessInstanceById(procDefId, businessId, variables);
            setNextAssignee(processInstance, usermap, userlist, sysUserVo, variables, bparallelGateway, bapprovedEG);
            return processInstance.getId();
        } catch (Exception e) {
            e.printStackTrace();
            throw new JeecgBootException("流程启动错误");
        }
    };

    /**
     * 获取下个节点信息,对并行与排它网关做处理
     *
     * @param processDefinition, variablesnew, usermap, variables, userlist, bparallelGateway
     *
     * @return
     */
    private void getNextFlowInfo(ProcessDefinition processDefinition, Map<String, Object> variablesnew, Map<String, Object> usermap,
                                 Map<String, Object> variables, List<String> userlist) {
        String definitionld = processDefinition.getId();        //获取bpm（模型）对象
        BpmnModel bpmnModel = repositoryService.getBpmnModel(definitionld);
        //传节点定义key获取当前节点
        List<Process> processes =  bpmnModel.getProcesses();
        //只处理发起人后面排它网关再后面是会签的情况，其它目前不考虑
        //List<UserTask> userTasks = process.findFlowElementsOfType(UserTask.class);
        List<FlowNode> flowNodes = processes.get(0).findFlowElementsOfType(FlowNode.class);
        List<SequenceFlow> outgoingFlows = flowNodes.get(1).getOutgoingFlows();
        //遍历返回下一个节点信息
        for (SequenceFlow outgoingFlow : outgoingFlows) {
            //类型自己判断（获取下个节点是网关还是节点）
            FlowElement targetFlowElement = outgoingFlow.getTargetFlowElement();
            //下个是节点
            if(targetFlowElement instanceof ExclusiveGateway){// 下个出口是排它网关的话,后一个用户任务又是会签的情况下需要approval的赋值处理，否则报错
                usermap =  GetExclusiveGatewayUser(targetFlowElement,variables);//还是需要返回用户与是否并发，因为并发要做特殊处理
                if(usermap != null) {
                    userlist = (ArrayList<String>) usermap.get("approval");
                    variablesnew.put("approval", userlist);
                }
                if(FindNextNodeUtil.GetExclusiveGatewayExpression(targetFlowElement)) {//下个出口是通用拒绝同意排它网关
                    variablesnew.put("bapprovedEG",true);
                }
                break;
            }
            if(targetFlowElement instanceof ParallelGateway){// 下个出口是并行网关的话,直接需要进行complete，否则报错
                variablesnew.put("bparallelGateway",true);
            }
        }
    }

    private String setNextAssignee(ProcessInstance processInstance, Map<String, Object> usermap,
                                   List<String> userlist, SysUserVo sysUser, Map<String, Object> variables,
                                   boolean bparallelGateway, boolean bapprovedEG) {
        // 1. 并发会签特殊处理（多实例会签）
        if((usermap.containsKey("isSequential")) && !(boolean)usermap.get("isSequential")) {
            return handleParallelMultiInstance(processInstance, userlist, sysUser);
        }
        else {
            // 2. 给第一步申请人节点设置任务执行人和意见
            Task task = taskService.createTaskQuery().processInstanceId(processInstance.getProcessInstanceId()).active().singleResult();
            if (Objects.nonNull(task)) {
                taskService.addComment(task.getId(), processInstance.getProcessInstanceId(),
                        FlowComment.NORMAL.getType(), sysUser.getRealname() + "发起流程申请");
                taskService.setAssignee(task.getId(), sysUser.getUsername());
            }

            // 3. 获取下一个节点数据及设置数据
            FlowNextDto nextFlowNode = flowTaskService.getNextFlowNode(task.getId(), variables);
            if(Objects.nonNull(nextFlowNode)) {
                if (Objects.nonNull(task)) {
                    Map<String, Object> nVariablesMap = taskService.getVariables(task.getId());
                    // 3.1 动态设置审批人监听器处理
                    if(nVariablesMap.containsKey("SetAssigneeTaskListener")) {
                        return handleSetAssigneeTaskListener(task, processInstance, variables, nVariablesMap);
                    }
                    // 3.2 动态设置部门负责人监听器处理
                    if(nVariablesMap.containsKey("SetDeptHeadTaskListener")) {
                        return handleSetDeptHeadTaskListener(task, processInstance, variables, nVariablesMap, nextFlowNode);
                    }
                }
                // 4. 下一个节点用户处理（包括单用户、多用户、多实例等）
                if(Objects.nonNull(nextFlowNode.getUserList())) {
                    return handleNextNodeUser(task, processInstance, variables, nextFlowNode, bparallelGateway);
                }
                // 5. 跳过流程特殊处理（AutoSkipTaskListener）
                else {
                    return handleAutoSkipTaskListener(task, processInstance, variables);
                }
            }
            // 6. 通用拒绝同意排它网关处理
            else {
                return handleApprovedExclusiveGateway(task, variables, bapprovedEG);
            }
        }
    }

    /**
     * 通用拒绝同意排它网关处理
     */
    private String handleApprovedExclusiveGateway(Task task, Map<String, Object> variables, boolean bapprovedEG) {
        if(bapprovedEG) {
            return "通用拒绝同意流程启动成功,请到我的待办里进行流程的提交流转.";
        }
        taskService.complete(task.getId(), variables);
        return "流程启动成功.";
    }

    /**
     * 跳过流程特殊处理（AutoSkipTaskListener）
     */
    private String handleAutoSkipTaskListener(Task task, ProcessInstance processInstance, Map<String, Object> variables) {
        List<UserTask> nextUserTask = FindNextNodeUtil.getNextUserTasks(repositoryService, task, variables);
        if (CollectionUtils.isNotEmpty(nextUserTask)) {
            List<FlowableListener> listlistener = nextUserTask.get(0).getTaskListeners();
            if(CollectionUtils.isNotEmpty(listlistener)) {
                String tasklistener =  listlistener.get(0).getImplementation();
                if(StringUtils.contains(tasklistener, "AutoSkipTaskListener")) {
                    taskService.complete(task.getId(), variables);
                    return "流程启动成功.";
                }else {
                    throw new JeecgBootException("流程启动失败,请检查流程设置人员！");
                }
            }else {
                throw new JeecgBootException("流程启动失败,请检查流程设置人员！");
            }
        }
        else {
            throw new JeecgBootException("流程启动失败,请检查流程设置人员！");
        }
    }

    /**
     * 下一个节点用户处理（包括单用户、多用户、多实例）
     */
    private String handleNextNodeUser(Task task, ProcessInstance processInstance, Map<String, Object> variables, FlowNextDto nextFlowNode, boolean bparallelGateway) {
        if( nextFlowNode.getUserList().size() == 1 ) {
            if (nextFlowNode.getUserList().get(0) != null) {
                if(StringUtils.equalsAnyIgnoreCase(nextFlowNode.getUserList().get(0).getUsername(), "${INITIATOR}")) {//对发起人做特殊处理
                    taskService.complete(task.getId(), variables);
                    return "流程启动成功给发起人.";
                }
                else if(nextFlowNode.getUserTask().getCandidateGroups().size()>0 && StringUtils.equalsAnyIgnoreCase(nextFlowNode.getUserTask().getCandidateGroups().get(0), "${DepManagerHandler.getUsers(execution)}")) {//对部门经理做特殊处理
                    //taskService.complete(task.getId(), variables);
                    return "流程启动成功给部门经理,请到我的待办里进行流程的提交流转.";
                }
                else {
                    taskService.complete(task.getId(), variables);
                    return "流程启动成功.";
                }
            }
            else {
                throw new JeecgBootException("审批人不存在，流程启动失败!");
            }
        }
        // 4.1 多实例会签处理（流程设计为多实例）
        else if(nextFlowNode.getType() == ProcessConstants.PROCESS_MULTI_INSTANCE ) {
            Map<String, Object> approvalmap = new HashMap<>();
            List<String> sysuserlist = nextFlowNode.getUserList().stream().filter(Objects::nonNull).map(obj-> (String) obj.getUsername()).collect(Collectors.toList());
            approvalmap.put("approval", sysuserlist);
            taskService.complete(task.getId(), approvalmap);
            if(!nextFlowNode.isBisSequential()){//对并发会签进行assignee单独赋值
                List<Task> nexttasklist = taskService.createTaskQuery().processInstanceId(processInstance.getProcessInstanceId()).active().list();
                int i=0;
                for (Task nexttask : nexttasklist) {
                    if(ObjectUtil.isNotEmpty(nexttasklist) && ObjectUtil.isNotEmpty(sysuserlist) && sysuserlist.size() == nexttasklist.size()) {
                        String assignee = sysuserlist.get(i).toString();
                        taskService.setAssignee(nexttask.getId(), assignee);
                        i++;
                    }
                }
            }
            return "多实例会签流程启动成功.";
        }
        // 4.2 多用户处理
        else if(nextFlowNode.getUserList().size() > 1) {
            if (bparallelGateway) {//后一个节点是并行网关的话
                taskService.complete(task.getId(), variables);
                return "流程启动成功.";
            }
            else {
                return "流程启动成功,请到我的待办里进行流程的提交流转.";
            }
        }
        else {
            return "流程启动失败,请检查流程设置人员！";
        }
    }

    /**
     * 动态设置部门负责人监听器处理
     */
    private String handleSetDeptHeadTaskListener(Task task, ProcessInstance processInstance, Map<String, Object> variables, Map<String, Object> nVariablesMap, FlowNextDto nextFlowNode) {
        if(nextFlowNode.getType() == ProcessConstants.PROCESS_MULTI_INSTANCE ) { //对多实例会签做特殊处理
            return "流程启动成功给发起人,请到我的待办里进行流程的提交流转.";
        }
        else {
            taskService.complete(task.getId(), variables);
            Task nexttask = taskService.createTaskQuery().processInstanceId(processInstance.getProcessInstanceId()).active().singleResult();
            if(Objects.nonNull(nexttask)) {
                if(Objects.nonNull((List<String>) nVariablesMap.get("SetDeptHeadTaskListener"))) {
                    if(((List<String>) nVariablesMap.get("SetDeptHeadTaskListener")).size() == 1) {//是否就一个人
                        taskService.setAssignee(nexttask.getId(), ((List<String>)nVariablesMap.get("SetDeptHeadTaskListener")).get(0).toString());
                        return "设置发起人部门负责人的任务监听器流程启动成功.";
                    }
                    else {
                        for (String username : ((List<String>) nVariablesMap.get("SetDeptHeadTaskListener"))) {
                            taskService.addCandidateUser(nexttask.getId(), username);
                        }
                        return "设置多个发起人部门负责人的任务监听器流程启动成功,目前用户可通过签收方式完成审批.";
                    }
                }
            }
        }
        return null;
    }

    /**
     * 动态设置审批人监听器处理
     */
    private String handleSetAssigneeTaskListener(Task task, ProcessInstance processInstance, Map<String, Object> variables, Map<String, Object> nVariablesMap) {
        taskService.complete(task.getId(), variables);
        Task nexttask = taskService.createTaskQuery().processInstanceId(processInstance.getProcessInstanceId()).active().singleResult();
        taskService.setAssignee(nexttask.getId(), nVariablesMap.get("SetAssigneeTaskListener").toString());
        return "通过动态设置审批人的任务监听器流程启动成功.";
    }

    /**
     * 并发会签特殊处理（多实例会签）
     * @param processInstance 流程实例
     * @param userlist 用户列表
     * @param sysUser 当前用户
     * @return Result
     */
    private String handleParallelMultiInstance(ProcessInstance processInstance, List<String> userlist, SysUserVo sysUser) {
        List<Task> nexttasklist = taskService.createTaskQuery().processInstanceId(processInstance.getProcessInstanceId()).active().list();
        int i=0;
        for (Task nexttask : nexttasklist) {
            String assignee = userlist.get(i).toString();
            taskService.addComment(nexttask.getId(), processInstance.getProcessInstanceId(),
                    FlowComment.NORMAL.getType(), sysUser.getRealname() + "发起流程申请");
            taskService.setAssignee(nexttask.getId(), assignee);
            i++;
        }
        return "多实例会签流程启动成功.";
    }

    /**
     * 获取排他网关分支名称、分支表达式、下一级任务节点
     * @param flowElement
     * @param variables
     */
    private Map<String, Object> GetExclusiveGatewayUser(FlowElement flowElement,Map<String, Object> variables){
        // 获取所有网关分支
        List<SequenceFlow> targetFlows=((ExclusiveGateway)flowElement).getOutgoingFlows();
        // 循环每个网关分支
        for(SequenceFlow sequenceFlow : targetFlows){
            // 获取下一个网关和节点数据
            FlowElement targetFlowElement=sequenceFlow.getTargetFlowElement();
            // 网关数据不为空
            if (StringUtils.isNotBlank(sequenceFlow.getConditionExpression())) {
                // 获取网关判断条件
                String expression = sequenceFlow.getConditionExpression();
                if (expression == null ||Boolean.parseBoolean(
                        String.valueOf(
                                FindNextNodeUtil.result(variables, expression.substring(expression.lastIndexOf("{") + 1, expression.lastIndexOf("}")))))) {
                    // 网关出线的下个节点是用户节点
                    if(targetFlowElement instanceof UserTask){
                        // 判断是否是会签
                        UserTask userTask = (UserTask) targetFlowElement;
                        MultiInstanceLoopCharacteristics multiInstance = userTask.getLoopCharacteristics();
                        if (Objects.nonNull(multiInstance)) {//下个节点是会签节点
                            Map<String, Object> approvalmap = new HashMap<>();
                            List<String> getuserlist =  getmultiInstanceUsers(multiInstance,userTask);
                            approvalmap.put("approval", getuserlist);
                            if(multiInstance.isSequential()) {
                                approvalmap.put("isSequential", true);
                            }
                            else {
                                approvalmap.put("isSequential", false);
                            }
                            return approvalmap;
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * 获取多实例会签用户信息
     * @param userTask
     * @param multiInstance
     *
     **/
    List<String> getmultiInstanceUsers(MultiInstanceLoopCharacteristics multiInstance,UserTask userTask) {
        List<String> sysuserlist = new ArrayList<>();
        List<String> rolelist = new ArrayList<>();
        rolelist = userTask.getCandidateGroups();
        List<String> userlist = new ArrayList<>();
        userlist = userTask.getCandidateUsers();
        if(rolelist.size() > 0) {
            List<SysUserVo> list = new ArrayList<SysUserVo>();
            for(String roleId : rolelist ){
                List<SysUserVo> templist = flowSystemService.getUsersByRoleId(roleId);
                for(SysUserVo sysuser : templist) {
                    SysUserVo sysUserTemp = flowSystemService.getUserByUsername(sysuser.getUsername());
                    List<String> listdepname = flowSystemService.getDepartNamesByUsername(sysuser.getUsername());
                    if(listdepname.size()>0){
                        sysUserTemp.setOrgCodeTxt(listdepname.get(0).toString());
                    }
                    list.add(sysUserTemp);
                }
            }
            sysuserlist = list.stream().filter(Objects::nonNull).map(obj-> (String) obj.getUsername()).collect(Collectors.toList());

        }
        else if(userlist.size() > 0) {
            List<SysUserVo> list = new ArrayList<SysUserVo>();
            for(String username : userlist) {
                SysUserVo sysUser =  flowSystemService.getUserByUsername(username);
                List<String> listdepname = flowSystemService.getDepartNamesByUsername(username);
                if(listdepname.size()>0){
                    sysUser.setOrgCodeTxt(listdepname.get(0).toString());
                }
                list.add(sysUser);
            }
            sysuserlist = list.stream().filter(Objects::nonNull).map(obj-> (String) obj.getUsername()).collect(Collectors.toList());
        }
        return sysuserlist;
    }

    @Override
    public List<Deployment> getDeploymentList(Set<String> ids) {
        if (CollUtil.isEmpty(ids)) {
            return emptyList();
        }
        List<Deployment> list = new ArrayList<>(ids.size());
        for (String id : ids) {
            addIfNotNull(list, getDeployment(id));
        }
        return list;
    }

    @Override
    public Deployment getDeployment(String id) {
        if (StrUtil.isEmpty(id)) {
            return null;
        }
        return repositoryService.createDeploymentQuery().deploymentId(id).singleResult();
    }

    @Override
    public List<ProcessDefinition> getProcessDefinitionListByDeploymentIds(Set<String> deploymentIds) {
        if (CollUtil.isEmpty(deploymentIds)) {
            return emptyList();
        }
        return repositoryService.createProcessDefinitionQuery().deploymentIds(deploymentIds).list();
    }

    @Override
    public void updateProcessDefinitionState(String id, Integer state) {
        ProcessDefinition processDefinition = repositoryService.getProcessDefinition(id);
        if (processDefinition == null) {
            throw new JeecgBootException("流程定义不存在");
        }

        // 激活
        if (Objects.equals(SuspensionState.ACTIVE.getStateCode(), state)) {
            if (processDefinition.isSuspended()) {
                repositoryService.activateProcessDefinitionById(id, false, null);
            }
            return;
        }
        // 挂起
        if (Objects.equals(SuspensionState.SUSPENDED.getStateCode(), state)) {
            // suspendProcessInstances = false，进行中的任务，不进行挂起。
            // 原因：只要新的流程不允许发起即可，老流程继续可以执行。
            if (!processDefinition.isSuspended()) {
                repositoryService.suspendProcessDefinitionById(id, false, null);
            }
            return;
        }
        log.error("[updateProcessDefinitionState][流程定义({}) 修改未知状态({})]", id, state);
    }

    @Override
    public ProcessDefinition getProcessDefinitionByDeploymentId(String deploymentId) {
        if (StrUtil.isEmpty(deploymentId)) {
            return null;
        }
        return repositoryService.createProcessDefinitionQuery().deploymentId(deploymentId).singleResult();
    }

    @Override
    public String createProcessDefinition(Model model, BpmModelMetaInfoVO modelMetaInfo, byte[] bpmnBytes) {
        // 创建 Deployment 部署
        Deployment deploy = repositoryService.createDeployment()
                .key(model.getKey()).name(model.getName()).category(model.getCategory())
                .addBytes(model.getKey() + BpmnModelConstants.BPMN_FILE_SUFFIX, bpmnBytes)
                .disableSchemaValidation() // 禁用 XML Schema 验证，因为有自定义的属性
                .deploy();

        // 设置 ProcessDefinition 的 category 分类
        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery()
                .deploymentId(deploy.getId()).singleResult();
        repositoryService.setProcessDefinitionCategory(definition.getId(), model.getCategory());
        // 注意 1，ProcessDefinition 的 key 和 name 是通过 BPMN 中的 <bpmn2:process /> 的 id 和 name 决定
        // 注意 2，目前该项目的设计上，需要保证 Model、Deployment、ProcessDefinition 使用相同的 key，保证关联性。
        // 否则，会导致 ProcessDefinition 的分页无法查询到。
        if (!Objects.equals(definition.getKey(), model.getKey())) {
            throw new JeecgBootException("流程定义的标识期望是("+ model.getKey() +")，当前是(" + definition.getKey() + ")，请修改 BPMN 流程图");
        }
        if (!Objects.equals(definition.getName(), model.getName())) {
            throw new JeecgBootException("流程定义的名字期望是("+ model.getName() +")，当前是("+ definition.getName() +")，请修改 BPMN 流程图");
        }
        return definition.getId();
    }

    @Override
    public ProcessDefinition getProcessDefinition(String id) {
        return repositoryService.getProcessDefinition(id);
    }

    @Override
    public List<ProcessNodeVo> getProcessNode(String id){
        List<ProcessNodeVo> processNodeVoList = new ArrayList<>();
        BpmnModel bpmnModel = repositoryService.getBpmnModel(id);
        Process mainProcess = bpmnModel.getMainProcess();
        Collection<FlowElement> flowElements = mainProcess.getFlowElements();
        for (FlowElement element : flowElements) {
            ProcessNodeVo node = new ProcessNodeVo();
            node.setProcDefId(id);
            node.setId(element.getId());
            node.setTitle(element.getName());
            if (element instanceof StartEvent) {
                // 开始节点
                node.setType(0);
            }
            else if (element instanceof UserTask) {
                // 用户任务
                node.setType(1);
                // 设置关联用户
//                node.setUsers(actNodeService.findUserByNodeId(element.getId(), id));
//                // 设置关联角色
//                node.setRoles(actNodeService.findRoleByNodeId(element.getId(), id));
//                // 设置关联部门
//                node.setDepartments(actNodeService.findDepartmentByNodeId(element.getId(), id));
//                // 设置关联部门负责人
//                node.setDepartmentManages(actNodeService.findDepartmentManageByNodeId(element.getId(), id));
//                // 是否设置发起人部门负责人
//                node.setChooseDepHeader(actNodeService.hasChooseDepHeader(element.getId(), id));
//                // 是否设置发起人
//                node.setChooseSponsor(actNodeService.hasChooseSponsor(element.getId(), id));
//
//                // 是否设置根据发起人部门确定角色人员
//                node.setBySponsorDept(actNodeService.hasBySponsorDept(element.getId(), id));
//
//                // 是否设置根据发起人事业部确定角色人员
//                node.setBySponsorDivision(actNodeService.hasBySponsorDivision(element.getId(), id));
//
//                // 设置表单变量
//                String variable = "";
//                List<String> formVariables = actNodeService.findFormVariableByNodeId(element.getId(), id);
//                for (String formVariable : formVariables) {
//                    variable = variable + formVariable + ",";
//                }
//                node.setFormVariables(variable.length() > 0 ? variable.substring(0, variable.length() - 1) : variable);
            }
            else if (element instanceof EndEvent) {
                // 结束
                node.setType(2);
            }
            else {
                // 排除其他连线或节点
                continue;
            }
            processNodeVoList.add(node);
        }

        return processNodeVoList;
    };

    @Override
    public void updateProcesConfig(FlowProcessConfigReqDto flowProcessConfigReqDto){
        //通过流程定义ID查询配置信息
        FlowProcessConfig flowProcessConfig = flowProcessConfigMapper.selectById(flowProcessConfigReqDto.getProcessDefId());
        //通过流程定义ID查询表单配置信息
        FlowFormBinding flowFormBindingExist = flowFormBindingMapper.selectFlowFormBindingByProcessDefId(flowProcessConfigReqDto.getProcessDefId());
        ProcessDefinition pd = repositoryService.getProcessDefinition(flowProcessConfigReqDto.getProcessDefId());
        if (pd == null) {
            throw new JeecgBootException("流程定义不存在");
        }
        //设置流程分类信息
        if (StrUtil.isNotBlank(flowProcessConfigReqDto.getCategoryId())) {
            repositoryService.setProcessDefinitionCategory(flowProcessConfigReqDto.getProcessDefId(), flowProcessConfigReqDto.getCategoryId());
            repositoryService.setDeploymentCategory(pd.getDeploymentId(), flowProcessConfigReqDto.getCategoryId());
        }
        //将更新信息赋值到流程配置对象，待后续保存
        BeanUtils.copyProperties(flowProcessConfigReqDto, flowProcessConfig);
        //名称不同的属性赋值
        flowProcessConfig.setIsLatest(flowProcessConfigReqDto.getLatest());
        flowProcessConfig.setId(flowProcessConfigReqDto.getProcessDefId());
        //更新流程配置信息
        flowProcessConfigMapper.updateById(flowProcessConfig);

        //是否存在表单配置数据
        if(flowFormBindingExist == null){
            //没有数据时插入表单绑定数据
            FlowFormBinding flowFormBinding = new FlowFormBinding();
            //表单配置信息赋值
            BeanUtils.copyProperties(flowProcessConfigReqDto, flowFormBinding);
            //不同属性赋值
            flowFormBinding.setTableName(flowProcessConfigReqDto.getBusinessTable());
            flowFormBinding.setFormRoute(flowProcessConfigReqDto.getRouteName());
            //插入表单配置信息
            flowFormBindingMapper.insert(flowFormBinding);
        }
        else{
            //表单配置信息赋值，更新表单绑定数据
            BeanUtils.copyProperties(flowProcessConfigReqDto, flowFormBindingExist);
            //不同属性赋值
            flowFormBindingExist.setTableName(flowProcessConfigReqDto.getBusinessTable());
            flowFormBindingExist.setFormRoute(flowProcessConfigReqDto.getRouteName());
            //更新表单配置信息
            flowFormBindingMapper.updateById(flowFormBindingExist);
        }
    };

    @Override
    public void editNodeUser(NodeUserReqDto nodeUserReqDto){
        if(nodeUserReqDto.getBySponsorDept() == null) {
            nodeUserReqDto.setBySponsorDept(false);
        };

        if(nodeUserReqDto.getBySponsorDivision() == null) {
            nodeUserReqDto.setBySponsorDivision(false);
        };

        // 删除其关联权限
        flowNodeConfigService.deleteByNodeId(nodeUserReqDto.getNodeId(), nodeUserReqDto.getProcDefId());

        // 分配新角色 不根据发起人部门和事业部选角色 type 0
        if (StringUtils.isNotEmpty(nodeUserReqDto.getRoleIds()) && !nodeUserReqDto.getBySponsorDept() && !nodeUserReqDto.getBySponsorDivision()) {
            for (String roleId : nodeUserReqDto.getRoleIds().split(",")) {
                FlowNodeConfig actNode = new FlowNodeConfig();
                actNode.setProcessDefId(nodeUserReqDto.getProcDefId());
                actNode.setNodeId(nodeUserReqDto.getNodeId());
                actNode.setAssigneeValue(roleId);
                actNode.setAssigneeType(0);
                flowNodeConfigService.save(actNode);
            }
        }

        // 分配新角色 根据发起人部门选角色 type 7
        if (StringUtils.isNotEmpty(nodeUserReqDto.getRoleIds()) && nodeUserReqDto.getBySponsorDept() && !nodeUserReqDto.getBySponsorDivision()) {
            for (String roleId : nodeUserReqDto.getRoleIds().split(",")) {
                FlowNodeConfig actNode = new FlowNodeConfig();
                actNode.setProcessDefId(nodeUserReqDto.getProcDefId());
                actNode.setNodeId(nodeUserReqDto.getNodeId());
                actNode.setAssigneeValue(roleId);
                actNode.setAssigneeType(7);
                flowNodeConfigService.save(actNode);
            }
        }

        // 分配新角色 根据发起人事业部选角色 type 8
        if (StringUtils.isNotEmpty(nodeUserReqDto.getRoleIds()) && !nodeUserReqDto.getBySponsorDept() && nodeUserReqDto.getBySponsorDivision()) {
            for (String roleId : nodeUserReqDto.getRoleIds().split(",")) {
                FlowNodeConfig actNode = new FlowNodeConfig();
                actNode.setProcessDefId(nodeUserReqDto.getProcDefId());
                actNode.setNodeId(nodeUserReqDto.getNodeId());
                actNode.setAssigneeValue(roleId);
                actNode.setAssigneeType(8);
                flowNodeConfigService.save(actNode);
            }
        }

        // 分配新用户 type 1
        if (StringUtils.isNotEmpty(nodeUserReqDto.getUserIds())) {
            for (String userId : nodeUserReqDto.getUserIds().split(",")) {
                FlowNodeConfig actNode = new FlowNodeConfig();
                actNode.setProcessDefId(nodeUserReqDto.getProcDefId());
                actNode.setNodeId(nodeUserReqDto.getNodeId());
                actNode.setAssigneeValue(userId);
                actNode.setAssigneeType(1);
                flowNodeConfigService.save(actNode);
            }
        }

        // 分配新部门 type 2
        if (StringUtils.isNotEmpty(nodeUserReqDto.getDepartmentIds())) {
            for (String departmentId : nodeUserReqDto.getDepartmentIds().split(",")) {
                FlowNodeConfig actNode = new FlowNodeConfig();
                actNode.setProcessDefId(nodeUserReqDto.getProcDefId());
                actNode.setNodeId(nodeUserReqDto.getNodeId());
                actNode.setAssigneeValue(departmentId);
                actNode.setAssigneeType(2);
                flowNodeConfigService.save(actNode);
            }
        }

        // 发起人 type =3
        if (nodeUserReqDto.getChooseSponsor() != null && nodeUserReqDto.getChooseSponsor()) {
            FlowNodeConfig actNode = new FlowNodeConfig();
            actNode.setProcessDefId(nodeUserReqDto.getProcDefId());
            actNode.setNodeId(nodeUserReqDto.getNodeId());
            actNode.setAssigneeType(3);
            flowNodeConfigService.save(actNode);
        }

        // 发起人的部门负责人 type=4
        if (nodeUserReqDto.getChooseDepHeader() != null && nodeUserReqDto.getChooseDepHeader()) {
            FlowNodeConfig actNode = new FlowNodeConfig();
            actNode.setProcessDefId(nodeUserReqDto.getProcDefId());
            actNode.setNodeId(nodeUserReqDto.getNodeId());
            actNode.setAssigneeType(4);
            flowNodeConfigService.save(actNode);
        }

        // 部门负责人 type =5
        if (StringUtils.isNotEmpty(nodeUserReqDto.getDepartmentManageIds())) {
            // 分配新部门负责人
            for (String departmentId : nodeUserReqDto.getDepartmentManageIds().split(",")) {
                FlowNodeConfig actNode = new FlowNodeConfig();
                actNode.setProcessDefId(nodeUserReqDto.getProcDefId());
                actNode.setNodeId(nodeUserReqDto.getNodeId());
                actNode.setAssigneeValue(departmentId);
                actNode.setAssigneeType(5);
                flowNodeConfigService.save(actNode);
            }
        }

        // 表单变量
        if (StringUtils.isNotEmpty(nodeUserReqDto.getFormVariables())) {
            for (String formVariable : nodeUserReqDto.getFormVariables().split(",")) {
                FlowNodeConfig actNode = new FlowNodeConfig();
                actNode.setProcessDefId(nodeUserReqDto.getProcDefId());
                actNode.setNodeId(nodeUserReqDto.getNodeId());
                actNode.setAssigneeValue(formVariable);
                actNode.setAssigneeType(6);
                flowNodeConfigService.save(actNode);
            }
        }
    }

    @Override
    public ProcessNodeVo getNextNode(String procDefId, String currNodeId, String procInsId){
        // 根据流程实例id获取业务表单数据
        FlowBusinessInstance actBusiness = flowBusinessInstanceMapper.selectByProcessInstanceId(procInsId);

        ProcessNodeVo node = new ProcessNodeVo();
        // 当前执行节点id
        ProcessDefinitionEntity dfe = (ProcessDefinitionEntity) ((RepositoryServiceImpl)repositoryService).getDeployedProcessDefinition(procDefId);


        return node;
    }

    @Override
    public ProcessNodeVo getNode(String procDefId, String nodeId, String tableName, String tableId) {
        ProcessNodeVo node = new ProcessNodeVo();
        // 设置关联用户

        if(org.apache.commons.lang.StringUtils.isEmpty(procDefId)){
            LambdaQueryWrapper<FlowBusinessInstance> queryWrapper = new LambdaQueryWrapper<>();
            FlowBusinessInstance businessInstance = flowBusinessInstanceMapper.selectByProcessInstanceTableIdAndName(tableId, tableName);
            procDefId = businessInstance.getProcessDefId();
        }
        List<LoginUser> users = getNodetUsers(procDefId, nodeId, tableName, tableId);
        node.setUsers(removeDuplicate(users));
        return node;
    }

    /**
     * 去重
     * @param list
     * @return
     */
    private List<LoginUser> removeDuplicate(List<LoginUser> list) {
        LinkedHashSet<LoginUser> set = new LinkedHashSet<>(list.size());
        set.addAll(list);
        list.clear();
        list.addAll(set);
        list.forEach(u -> {
            u.setPassword(null);
        });
        return list;
    }

    /**
     * 设置节点审批人
     * @param nodeId
     */
    public List<LoginUser> getNodetUsers(String procDefId, String nodeId, String tableName, String tableId){
        // 直接选择人员
        List<LoginUser> users = flowNodeConfigService.findUserByNodeId(nodeId,procDefId);
        // 根据角色选择 type0 不根据发起人部门来获取角色
        List<SysRoleVo> rolesOfType0 = flowNodeConfigService.findRoleByNodeIdOfType(nodeId, procDefId, "0");
        if(rolesOfType0 !=null && !rolesOfType0.isEmpty()){
            //List<LoginUser> userList = flowNodeConfigService.findUserByRoleIds(rolesOfType0);
            //users.addAll(userList);
        }

//        // 根据角色选择 type7 根据发起人部门来获取角色 TODO 有问题 如果是子部门 需要查上一级?
//        List<String> rolesOfType7 = flowNodeConfigService.findRoleByNodeIdOfType(nodeId,procDefId,"7");
//        if (!CollectionUtils.isEmpty(rolesOfType7)) {
//            List<LoginUser> userList = actNodeService.findUserByRoleIds(rolesOfType7);
//            List<LoginUser> filteredUsers = filterUsersByDepartment(userList, tableName, tableId, nodeId, "7");
//            users.addAll(filteredUsers);
//        }
//
//        // 根据角色选择 type8 根据发起人事业部来获取角色
//        List<String> rolesOfType8 = actNodeService.findRoleByNodeIdOfType(nodeId,procDefId,"8");
//        if(rolesOfType8 !=null && !rolesOfType8.isEmpty()){
//            List<LoginUser> userList = actNodeService.findUserByRoleIds(rolesOfType8);
//            List<LoginUser> filteredUsers = filterUsersByDepartment(userList, tableName, tableId, nodeId, "8");
//            users.addAll(filteredUsers);
//        }
//
//        // 部门
//        List<Department> departments = actNodeService.findDepartmentByNodeId(nodeId,procDefId);
//        for (Department d : departments){
//            List<LoginUser> userList = actNodeService.findUserDepartmentId(d.getId());
//            users.addAll(userList);
//        }
//
//        // 部门负责人
//        List<Department> departmentManages = actNodeService.findDepartmentManageByNodeId(nodeId,procDefId);
//        for (Department d : departmentManages){
//            List<LoginUser> userList = actNodeService.findUserDepartmentManageId(d.getId());
//            users.addAll(userList);
//        }
//        // 发起人部门负责人
//        if(actNodeService.hasChooseDepHeader(nodeId,procDefId)){
//            List<LoginUser> allUser = actNodeService.queryAllUser();
//            //申请人的部门负责人
//            String createBy = getCreateBy(tableName,tableId);
//            List<String> departIds = sysBaseAPI.getDepartIdsByUsername(createBy);
//
//            for (String departId : departIds) {
//                List<LoginUser> collect = allUser.stream().filter(u -> u.getDepartIds() != null && u.getDepartIds().contains(departId)).collect(Collectors.toList());
//                users.addAll(collect);
//            }
//        }
//        // 发起人
//        if(actNodeService.hasChooseSponsor(nodeId,procDefId)){
//            String createBy = getCreateBy(tableName,tableId);
//            LoginUser userByName = sysBaseAPI.getUserByName(createBy);
//            users.add(userByName);
//        }
//        // 表单变量
//        //TODO hyg need considering how to use form var
//        if(actNodeService.hasFormVariable(nodeId,procDefId) && false){
//            List<String> variableNames = actNodeService.findFormVariableByNodeId(nodeId,procDefId);
//            if(!variableNames.isEmpty()){
//                Map<String, Object> applyForm = actBusinessService.getApplyForm(tableId, tableName);
//                for(String variable : variableNames){
//                    // 变量类型
//                    String type = "user";
//                    String paramName = variable;
//
//                    int i = variable.indexOf(":");
//                    if(i>0){
//                        type = variable.substring(i + 1);
//                        paramName = variable.substring(0,i);
//                    }
//                    // 获取表单变量的值
//                    String paramVal = (String)applyForm.get(paramName);
//
//                    if(org.apache.commons.lang.StringUtils.isNotEmpty(paramVal)){
//                        for(String val : org.apache.commons.lang.StringUtils.split(paramVal,',')) {
//                            if(org.apache.commons.lang.StringUtils.equalsIgnoreCase(type,"role")){
//                                List<LoginUser> roleUsers = actNodeService.findUserByRoleId(val);
//                                users.addAll(roleUsers);
//                            }else if(org.apache.commons.lang.StringUtils.equalsIgnoreCase(type,"user")){
//                                LoginUser user = sysBaseAPI.getUserByIdStr(val);
//                                if(user!=null){
//                                    users.add(user);
//                                }
//                            }else if(org.apache.commons.lang.StringUtils.equalsIgnoreCase(type,"dept")){
//                                List<LoginUser> depUsers = actNodeService.findUserDepartmentId(val);
//                                users.addAll(depUsers);
//                            }else if(org.apache.commons.lang.StringUtils.equalsIgnoreCase(type,"deptManage")){
//                                List<LoginUser> depManageUsers = actNodeService.findUserDepartmentManageId(val);
//                                users.addAll(depManageUsers);
//                            }
//                        }
//
//                    }
//
//
//                }
//            }
//        }

        // 过滤掉删除用户
        users = users.stream().filter(u->StrUtil.equals("0",u.getDelFlag()+"")).collect(Collectors.toList());
        return users;
    }
}
