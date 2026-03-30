package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ProcessDefinition;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.flowable.dto.*;
import org.jeecg.modules.flowable.dto.define.FlowProcessConfigReqDto;
import org.jeecg.modules.flowable.dto.define.NodeUserReqDto;
import org.jeecg.modules.flowable.entity.FlowForm;
import org.jeecg.modules.flowable.entity.FlowProcessConfig;
import org.jeecg.modules.flowable.vo.model.BpmModelMetaInfoVO;
import org.jeecg.modules.flowable.vo.process.ProcessNodeVo;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.jeecg.modules.flowable.utils.CollectionUtils.convertMap;

/**
 * 流程定义管理服务接口
 */
public interface IFlowDefinitionService {

    /**
     * 分页查询流程定义列表
     * @param pageNo 页码
     * @param pageSize 每页大小
     * @param flowProcDefDto
     * @return 分页结果
     */
    Page<FlowProcDefDto> list(Integer pageNo, Integer pageSize, FlowProcDefDto flowProcDefDto);

    IPage<FlowProcDefDto> queryPage(Page<FlowProcDefDto> page, String name);

    IPage<FlowProcDefDto> queryPublishPage(Page<FlowProcDefDto> page, String name);

    /**
     * 根据传入的数据保存流程模型
     *
     * @param dto 流程保存数据
     *
     * @return
     */
    String saveBpmnModel(FlowDeployDto dto);

    /**
     * 导入流程文件
     *
     * @param dto
     * @param in
     * @return deployId
     */
    String importFile(FlowDeployDto dto, InputStream in);

    /**
     * 获取流程定义的 BPMN XML
     * @param definitionId 流程定义ID
     * @return BPMN XML 字符串
     */
    String getBpmnXml(String definitionId);

    /**
     * 挂起流程定义
     * @param definitionId 流程定义ID
     */
    void suspend(String definitionId);

    /**
     * 激活流程定义
     * @param definitionId 流程定义ID
     */
    void activate(String definitionId);

    /**
     * 删除流程定义（校验无运行中实例）
     * @param deploymentId 部署ID
     */
    void delete(String deploymentId);

    /**
     * 读取图片文件
     * @param deployId
     * @return
     */
    InputStream readImage(String deployId);

    /**
     * 根据流程定义ID启动流程实例
     *
     * @param procDefId
     * @param variables
     * @return
     */
    String startProcessInstanceById(String procDefId, Map<String, Object> variables);

    /**
     * 根据流程定义Key启动流程实例
     *启动最新一个版本
     * @param procDefKey
     * @param variables
     * @return
     */
    String startProcessInstanceByKey(String procDefKey, Map<String, Object> variables);

    /**
     * 根据流程定义ID和业务书ID启动流程实例
     *
     * @param procDefId
     * @param businessId
     * @param variables
     * @return
     */
    String startProcessInstanceById(String procDefId, String businessId, Map<String, Object> variables);

    /**
     * 获得 ids 对应的 Deployment Map
     *
     * @param ids 部署编号的数组
     * @return 流程部署 Map
     */
    default Map<String, Deployment> getDeploymentMap(Set<String> ids) {
        return convertMap(getDeploymentList(ids), Deployment::getId);
    }

    /**
     * 获得 ids 对应的 Deployment 数组
     *
     * @param ids 部署编号的数组
     * @return 流程部署的数组
     */
    List<Deployment> getDeploymentList(Set<String> ids);

    /**
     * 获得 id 对应的 Deployment
     *
     * @param id 部署编号
     * @return 流程部署
     */
    Deployment getDeployment(String id);

    /**
     * 获得 deploymentIds 对应的 ProcessDefinition 数组
     *
     * @param deploymentIds 部署编号的数组
     * @return 流程定义的数组
     */
    List<ProcessDefinition> getProcessDefinitionListByDeploymentIds(Set<String> deploymentIds);

    /**
     * 更新流程定义状态
     *
     * @param id 流程定义的编号
     * @param state 状态
     */
    void updateProcessDefinitionState(String id, Integer state);

    /**
     * 获得 deploymentId 对应的 ProcessDefinition
     *
     * @param deploymentId 部署编号
     * @return 流程定义
     */
    ProcessDefinition getProcessDefinitionByDeploymentId(String deploymentId);

    /**
     * 基于流程模型，创建流程定义
     *
     * @param model 流程模型
     * @param modelMetaInfo 流程模型元信息
     * @param bpmnBytes BPMN XML 字节数组
     * @return 流程编号
     */
    String createProcessDefinition(Model model, BpmModelMetaInfoVO modelMetaInfo, byte[] bpmnBytes);

    /**
     * 获得流程定义编号对应的 ProcessDefinition
     *
     * @param id 流程定义编号
     * @return 流程定义
     */
    ProcessDefinition getProcessDefinition(String id);

    /**
     * 获取流程审批节点
     * @param id
     * @return
     */
    List<ProcessNodeVo> getProcessNode(String id);

    /**
     * 更新流程配置信息（关联表单）
     */
    void updateProcesConfig(FlowProcessConfigReqDto flowProcessConfigReqDto);

    /**
     * 编辑节点分配用户
     * @param nodeUserReqDto
     */
    void editNodeUser(NodeUserReqDto nodeUserReqDto);

    /**
     * 通过当前节点定义id获取下一个节点
     * @param procDefId
     * @param currNodeId
     * @param procInsId
     * @return
     */
    public ProcessNodeVo getNextNode(String procDefId, String currNodeId, String procInsId);

    /**
     * 通过节点nodeId获取审批人
     * @param procDefId
     * @param nodeId
     * @param ableName
     * @param tableId
     * @return
     */
    public ProcessNodeVo getNode(String procDefId, String nodeId, String ableName, String tableId);
}
