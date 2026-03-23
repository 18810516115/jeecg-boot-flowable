package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.flowable.bpmn.model.BpmnModel;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.flowable.dto.*;
import java.io.InputStream;
import java.util.Map;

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
}
