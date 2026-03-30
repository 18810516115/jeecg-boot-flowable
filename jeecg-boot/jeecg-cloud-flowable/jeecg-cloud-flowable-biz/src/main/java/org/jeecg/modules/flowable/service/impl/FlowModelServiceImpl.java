package org.jeecg.modules.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.*;
import org.flowable.common.engine.impl.db.SuspensionState;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ModelQuery;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.jeecg.common.config.TenantContext;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.flowable.dto.FlowProcDefDto;
import org.jeecg.modules.flowable.entity.FlowForm;
import org.jeecg.modules.flowable.entity.FlowProcessConfig;
import org.jeecg.modules.flowable.enums.definition.BpmModelFormTypeEnum;
import org.jeecg.modules.flowable.enums.definition.BpmModelTypeEnum;
import org.jeecg.modules.flowable.enums.definition.BpmTaskCandidateStrategyEnum;
import org.jeecg.modules.flowable.enums.task.BpmReasonEnum;
import org.jeecg.modules.flowable.mapper.FlowProcessConfigMapper;
import org.jeecg.modules.flowable.service.IFlowDefinitionService;
import org.jeecg.modules.flowable.service.IFlowFormService;
import org.jeecg.modules.flowable.service.IFlowModelService;
import org.jeecg.modules.flowable.utils.BpmnModelUtils;
import org.jeecg.modules.flowable.utils.JsonUtils;
import org.jeecg.modules.flowable.utils.ValidationUtils;
import org.jeecg.modules.flowable.vo.model.BpmModelMetaInfoVO;
import org.jeecg.modules.flowable.vo.model.BpmModelSaveReqVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import java.util.*;
import org.jeecg.modules.flowable.convert.BpmModelConvert;

import static org.jeecg.modules.flowable.utils.BpmnModelUtils.parseCandidateStrategy;
import static org.jeecg.modules.flowable.utils.CollectionUtils.convertMap;

/**
 * 流程模型实现：主要进行 Flowable {@link Model} 的维护
 *
 * @author yunlongn
 * @author maoxy
 * @author jason
 */
@Service
@Validated
@Slf4j
public class FlowModelServiceImpl implements IFlowModelService {
    @Autowired
    private RepositoryService repositoryService;
    @Autowired
    private IFlowDefinitionService processDefinitionService;
    @Autowired
    private IFlowFormService flowFormService;
    @Autowired
    private HistoryService historyService;
    @Autowired
    private RuntimeService runtimeService;
    @Autowired
    private TaskService taskService;
    @Autowired
    FlowProcessConfigMapper flowProcessConfigMapper;

    @Override
    public Page<Model> getModelList(Integer pageNo, Integer pageSize, String name) {
        ModelQuery modelQuery = repositoryService.createModelQuery();
        if (StrUtil.isNotEmpty(name)) {
            modelQuery.modelNameLike("%" + name + "%");
        }

        // 获取总数
        long total = modelQuery.count();

        // 分页查询
        int firstResult = (pageNo - 1) * pageSize;
        List<Model> models = modelQuery.listPage(firstResult, pageSize);

        // 构建分页结果
        Page<Model> page = new Page<>(pageNo, pageSize, total);
        page.setRecords(models);
        return page;
    }

    @Override
    public Long getModelCountByCategory(String category) {
        return repositoryService.createModelQuery()
                .modelCategory(category)
                .count();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createModel(@Valid BpmModelSaveReqVO createReqVO) {
        //流程类型固定为bpmn，固定表单类型为业务表单
        createReqVO.setType(10);
        createReqVO.setFormType(20);
        if (!ValidationUtils.isXmlNCName(createReqVO.getKey())) {
            throw new JeecgBootException("流程标识格式不正确，需要以字母或下划线开头，后接任意字母、数字、中划线、下划线、句点！");
        }
        // 1. 校验流程标识已经存在
        Model keyModel = getModelByKey(createReqVO.getKey());
        if (keyModel != null) {
            throw new JeecgBootException("已经存在该流程标识的流程");
        }

        // 2. 创建 Model 对象
        //createReqVO.setSort(System.currentTimeMillis()); // 使用当前时间，作为排序
        Model model = repositoryService.newModel();
        BpmModelConvert.INSTANCE.copyToModel(model, createReqVO);

        // 3. 保存模型
        saveModel(model, createReqVO);
        return model.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 因为进行多个操作，所以开启事务
    public void updateModel(String userId, BpmModelSaveReqVO updateReqVO) {
        // 1. 校验流程模型存在
        Model model = validateModelManager(updateReqVO.getId(), userId);

        // 2. 填充 Model 信息
        BpmModelConvert.INSTANCE.copyToModel(model, updateReqVO);

        // 3. 保存模型
        saveModel(model, updateReqVO);
    }

    /**
     * 保存模型的基本信息、流程图
     *
     * @param model 模型
     * @param saveReqVO 保存信息
     */
    private void saveModel(Model model, BpmModelSaveReqVO saveReqVO) {
        // 1. 保存模型的基础信息
        repositoryService.saveModel(model);

        // 2. 保存流程图
        if (StrUtil.isNotEmpty(saveReqVO.getBpmnXml())) {
            updateModelBpmnXml(model.getId(), saveReqVO.getBpmnXml());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateModelSortBatch(String userId, List<String> ids) {
        // 1.1 校验流程模型存在
        List<Model> models = repositoryService.createModelQuery().list();
        models.removeIf(model -> !ids.contains(model.getId()));
        if (ids.size() != models.size()) {
            throw new JeecgBootException("流程模型不存在");
        }
        Map<String, Model> modelMap = convertMap(models, Model::getId);
        // 1.2 校验是否为管理员
        ids.forEach(id -> validateModelManager(id, userId));

        // 保存排序
        long sort = System.currentTimeMillis(); // 使用时间戳 - i 作为排序
        for (int i = ids.size() - 1; i > 0; i--) {
            Model model = modelMap.get(ids.get(i));
            // 更新模型
            BpmModelMetaInfoVO metaInfo = BpmModelConvert.INSTANCE.parseMetaInfo(model);
            model.setMetaInfo(JsonUtils.toJsonString(metaInfo));
            repositoryService.saveModel(model);
            sort--;
        }
    }

    //校验模型是否存在
    private Model validateModelExists(String id) {
        Model model = repositoryService.getModel(id);
        if (model == null) {
            throw new JeecgBootException("流程模型不存在");
        }
        return model;
    }

    /**
     * 校验是否有流程模型的管理权限
     *
     * @param id     流程模型编号
     * @param userId 用户编号
     * @return 流程模型
     */
    private Model validateModelManager(String id, String userId) {
        Model model = validateModelExists(id);
//        BpmModelMetaInfoVO metaInfo = BpmModelConvert.INSTANCE.parseMetaInfo(model);
//        if (metaInfo == null || !CollUtil.contains(metaInfo.getManagerUserIds(), userId)) {
//            throw new JeecgBootException("操作流程失败，原因：你不是该流程(" + model.getName() + ")的管理员");
//        }
        return model;
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 因为进行多个操作，所以开启事务
    public void deployModel(String userId, String id) {
        // 1.1 校验流程模型存在
        Model model = validateModelManager(id, userId);
        BpmModelMetaInfoVO metaInfo = BpmModelConvert.INSTANCE.parseMetaInfo(model);
        // 1.2 校验流程图
        byte[] bpmnBytes = getModelBpmnXML(model.getId());
        validateBpmnXml(bpmnBytes, metaInfo.getType());
        // 1.3 校验表单
        //FlowForm form = validateFormConfig(metaInfo);
        // 1.4 校验任务分配规则已配置
        //taskCandidateInvoker.validateBpmnConfig(bpmnBytes);

        // 2.1 创建流程定义
        String definitionId = processDefinitionService.createProcessDefinition(model, metaInfo, bpmnBytes);

        // 2.2 将老的流程定义进行挂起。也就是说，只有最新部署的流程定义，才可以发起任务。
        updateProcessDefinitionSuspended(model.getDeploymentId());

        // 2.3 更新 model 的 deploymentId，进行关联
        ProcessDefinition definition = processDefinitionService.getProcessDefinition(definitionId);
        model.setDeploymentId(definition.getDeploymentId());
        repositoryService.saveModel(model);

        // 2.4 保存扩展流程至数据库(后续自主增加的表)
        List<ProcessDefinition> list = repositoryService.createProcessDefinitionQuery().deploymentId(definition.getDeploymentId()).list();
        for (ProcessDefinition pd : list) {
            FlowProcessConfig flowProcessConfig = new FlowProcessConfig();
            flowProcessConfig.setId(pd.getId());
            flowProcessConfig.setProcessKey(model.getKey());
            flowProcessConfig.setDeploymentId(definition.getDeploymentId());
            flowProcessConfig.setDescription(metaInfo.getDescription());
            flowProcessConfig.setVersion(pd.getVersion());
            flowProcessConfigMapper.setAllOldByProcessKey(model.getKey());
            flowProcessConfig.setIsLatest(1);
            flowProcessConfigMapper.insert(flowProcessConfig);
        }
    }

    private void validateBpmnXml(byte[] bpmnBytes, Integer type) {
        BpmnModel bpmnModel = BpmnModelUtils.getBpmnModel(bpmnBytes);
        if (bpmnModel == null) {
            throw new JeecgBootException("流程模型不存在");
        }
        // 1. 没有 StartEvent
        StartEvent startEvent = BpmnModelUtils.getStartEvent(bpmnModel);
        if (startEvent == null) {
            throw new JeecgBootException("部署流程失败，原因：BPMN 流程图中，没有开始事件");
        }
        // 2. 校验 UserTask 的 name 都配置了
        List<UserTask> userTasks = BpmnModelUtils.getBpmnModelElements(bpmnModel, UserTask.class);
        userTasks.forEach(userTask -> {
            if (StrUtil.isEmpty(userTask.getName())) {
                throw new JeecgBootException("部署流程失败，原因：BPMN 流程图中，用户任务("+ userTask.getId() +")的名字不存在");
            }
        });
        // 3. 校验第一个用户任务节点的规则类型是否为“审批人自选”，BPMN 设计器，校验第一个用户任务节点，SIMPLE 设计器，第一个节点固定为发起人所以校验第二个用户任务节点
        UserTask firUserTask = CollUtil.get(userTasks, BpmModelTypeEnum.BPMN.getType().equals(type) ? 0 : 1);
        if (firUserTask == null) {
            return;
        }
        Integer candidateStrategy = parseCandidateStrategy(firUserTask);
        if (Objects.equals(candidateStrategy, BpmTaskCandidateStrategyEnum.APPROVE_USER_SELECT.getStrategy())) {
            throw new JeecgBootException("部署流程失败，原因：首个任务("+ firUserTask.getName() +")的审批人不能是【审批人自选】");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteModel(String userId, String id) {
        // 校验流程模型存在
        Model model = validateModelManager(id, userId);

        // 执行删除
        repositoryService.deleteModel(id);
        // 禁用流程定义
        updateProcessDefinitionSuspended(model.getDeploymentId());
    }

    @Override
    public void cleanModel(String userId, String id) {
        // 1. 校验流程模型存在
        Model model = validateModelManager(id, userId);

        // 2. 清理所有流程数据
        // 2.1 先取消所有正在运行的流程
        List<ProcessInstance> processInstances = runtimeService.createProcessInstanceQuery()
                .processDefinitionKey(model.getKey()).list();
        processInstances.forEach(processInstance -> {
            runtimeService.deleteProcessInstance(processInstance.getId(), BpmReasonEnum.CANCEL_BY_SYSTEM.getReason());
            historyService.deleteHistoricProcessInstance(processInstance.getId());
            //processInstanceCopyService.deleteProcessInstanceCopy(processInstance.getId());
        });
        // 2.2 再从历史中删除所有相关的流程数据
        List<HistoricProcessInstance> historicProcessInstances = historyService.createHistoricProcessInstanceQuery()
                .processDefinitionKey(model.getKey()).list();
        historicProcessInstances.forEach(historicProcessInstance -> {
            historyService.deleteHistoricProcessInstance(historicProcessInstance.getId());
            //processInstanceCopyService.deleteProcessInstanceCopy(historicProcessInstance.getId());
        });
        // 2.3 清理所有 Task
        List<Task> tasks = taskService.createTaskQuery().processDefinitionKey(model.getKey()).list();
        tasks.forEach(task -> taskService.deleteTask(task.getId(),BpmReasonEnum.CANCEL_BY_PROCESS_CLEAN.getReason()));
    }

    @Override
    public void updateModelState(String userId, String id, Integer state) {
        // 1.1 校验流程模型存在
        Model model = validateModelManager(id, userId);
        // 1.2 校验流程定义存在
        ProcessDefinition definition = processDefinitionService.getProcessDefinitionByDeploymentId(model.getDeploymentId());
        if (definition == null) {
            throw new JeecgBootException("流程定义不存在");
        }

        // 2. 更新状态
        processDefinitionService.updateProcessDefinitionState(definition.getId(), state);
    }

    @Override
    public BpmnModel getBpmnModelByDefinitionId(String processDefinitionId) {
        return repositoryService.getBpmnModel(processDefinitionId);
    }

    /**
     * 校验流程表单已配置
     *
     * @param metaInfo 流程模型元数据
     * @return 表单配置
     */
    private FlowForm validateFormConfig(BpmModelMetaInfoVO metaInfo) {
        if (metaInfo == null || metaInfo.getFormType() == null) {
            throw new JeecgBootException("部署流程失败，原因：流程表单未配置");
        }
        // 校验表单存在
        if (Objects.equals(metaInfo.getFormType(), BpmModelFormTypeEnum.NORMAL.getType())) {
            //流程表单
            if (metaInfo.getFormId() == null) {
                throw new JeecgBootException("部署流程失败，原因：流程表单未配置");
            }
            FlowForm form = flowFormService.getById(metaInfo.getFormId());
            if (form == null) {
                throw new JeecgBootException("流程表单不存在");
            }
            return form;
        }
        else if (Objects.equals(metaInfo.getFormType(), BpmModelFormTypeEnum.CUSTOM.getType())) {
            //业务表单
            if (metaInfo.getFormId() == null) {
                throw new JeecgBootException("部署流程失败，原因：业务表单未配置");
            }
            FlowForm form = flowFormService.getById(metaInfo.getFormId());
            if (form == null) {
                throw new JeecgBootException("业务表单不存在");
            }
            return form;
        }
        else {
            return null;
        }
    }

    @Override
    public void updateModelBpmnXml(String id, String bpmnXml) {
        if (StrUtil.isEmpty(bpmnXml)) {
            return;
        }
        repositoryService.addModelEditorSource(id, StrUtil.utf8Bytes(bpmnXml));
    }

    /**
     * 挂起 deploymentId 对应的流程定义
     * <p>
     * 注意：这里一个 deploymentId 只关联一个流程定义
     *
     * @param deploymentId 流程发布Id
     */
    private void updateProcessDefinitionSuspended(String deploymentId) {
        if (StrUtil.isEmpty(deploymentId)) {
            return;
        }
        ProcessDefinition oldDefinition = processDefinitionService.getProcessDefinitionByDeploymentId(deploymentId);
        if (oldDefinition == null) {
            return;
        }
        processDefinitionService.updateProcessDefinitionState(oldDefinition.getId(), SuspensionState.SUSPENDED.getStateCode());
    }

    private Model getModelByKey(String key) {
        return repositoryService.createModelQuery()
                .modelKey(key).singleResult();
    }

    @Override
    public Model getModel(String id) {
        return repositoryService.getModel(id);
    }

    @Override
    public byte[] getModelBpmnXML(String id) {
        return repositoryService.getModelEditorSource(id);
    }

}