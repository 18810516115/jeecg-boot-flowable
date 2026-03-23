package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.flowable.bpmn.model.UserTask;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.flowable.dto.FlowNextDto;
import org.jeecg.modules.flowable.dto.FlowResultDto;
import org.jeecg.modules.flowable.dto.FlowTaskDto;
import org.jeecg.modules.flowable.dto.FlowViewerDto;
import org.jeecg.modules.flowable.vo.FlowTaskVo;
import org.jeecg.modules.flowable.vo.FlowQueryVo;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * @author Tony
 * @date 2021-04-03 14:42
 */
public interface IFlowTaskService {

    /**
     * 审批任务
     *
     * @param task 请求实体参数
     */
    FlowResultDto complete(FlowTaskVo task);

    /**
     * 驳回任务
     *
     * @param flowTaskVo
     */
    void taskReject(FlowTaskVo flowTaskVo);

    /**
     * 退回任务
     *
     * @param flowTaskVo 请求实体参数
     */
    void taskReturn(FlowTaskVo flowTaskVo);

    /**
     * 获取所有可回退的节点
     *
     * @param flowTaskVo
     * @return
     */
    List<UserTask> findReturnTaskList(FlowTaskVo flowTaskVo);

    /**
     * 删除任务
     *
     * @param flowTaskVo 请求实体参数
     */
    void deleteTask(FlowTaskVo flowTaskVo);

    /**
     * 认领/签收任务
     *
     * @param flowTaskVo 请求实体参数
     */
    void claim(FlowTaskVo flowTaskVo);

    /**
     * 取消认领/签收任务
     *
     * @param flowTaskVo 请求实体参数
     */
    void unClaim(FlowTaskVo flowTaskVo);

    /**
     * 委派任务
     *
     * @param flowTaskVo 请求实体参数
     */
    void delegateTask(FlowTaskVo flowTaskVo);

    /**
     * 任务归还
     *
     * @param flowTaskVo 请求实体参数
     */
    void resolveTask(FlowTaskVo flowTaskVo);

    /**
     * 转办任务
     *
     * @param flowTaskVo 请求实体参数
     */
    void assignTask(FlowTaskVo flowTaskVo);

    /**
     * 多实例加签
     * @param flowTaskVo
     */
    void addMultiInstanceExecution(FlowTaskVo flowTaskVo);

    /**
     * 多实例减签
     * @param flowTaskVo
     */
    void deleteMultiInstanceExecution(FlowTaskVo flowTaskVo);

    /**
     * 我发起的流程
     * @param queryVo  请求参数
     * @return
     */
    Page<FlowTaskDto> myProcess(FlowQueryVo queryVo);

    /**
     * 取消申请
     * 目前实现方式: 直接将当前流程变更为已完成
     * @param flowTaskVo
     * @return
     */
    Boolean stopProcess(FlowTaskVo flowTaskVo);

    /**
     * 撤回流程
     * @param flowTaskVo
     * @return
     */
    Boolean revokeProcess(FlowTaskVo flowTaskVo);

    /**
     * 代办任务列表
     *
     * @param queryVo  请求参数
     * @return
     */
    Page<FlowTaskDto> todoList(FlowQueryVo queryVo);

    /**
     * 已办任务列表
     *
     * @param queryVo  请求参数
     * @return
     */
    Page<FlowTaskDto> finishedList(FlowQueryVo queryVo);

    /**
     * 流程历史流转记录
     *
     * @param procInsId 流程实例Id
     * @return
     */
    Map<String, Object> flowRecord(String procInsId, String deployId);

    /**
     * 根据任务ID查询挂载的表单信息
     *
     * @param taskId 任务Id
     * @return
     */
    String getTaskForm(String taskId);

    /**
     * 获取流程过程图
     * @param processId
     * @return
     */
    InputStream diagram(String processId);

    /**
     * 获取流程执行节点
     * @param procInsId
     * @return
     */
    List<FlowViewerDto> getFlowViewer(String procInsId, String executionId);

    /**
     * 获取流程执行过程
     * @param procInsId
     * @return
     */
    List<FlowViewerDto> getFlowViewer(String procInsId);

    /**
     * 获取流程变量
     * @param taskId
     * @return
     */
    Map<String, Object> processVariables(String taskId);

    /**
     * 获取下一节点
     * @param taskId
     * @param values 任务
     * @return
     */
    FlowNextDto getNextFlowNode(String taskId, Map<String, Object> values);

    FlowNextDto getNextFlowNodeByStart(FlowTaskVo flowTaskVo);

    /**
     * 流程初始化表单
     * @param deployId
     * @return
     */
    String flowFormData(String deployId);

    /**
     * 流程节点信息
     * @param procInsId
     * @return
     */
    Map<String, Object> flowXmlAndNode(String procInsId,String deployId);

    /**
     * 流程节点表单
     * @param taskId 流程任务编号
     * @return
     */
    Map<String, Object> flowTaskForm(String taskId) throws Exception;

    /**
     * 流程节点信息
     * @param procInsId
     * @param elementId
     * @return
     */
    FlowTaskDto flowTaskInfo(String procInsId, String elementId);

    /**
     * 代签任务列表
     *
     * @param pageNo  当前页码
     * @param pageSize 每页条数
     * @return
     */
    Page<FlowTaskDto> claimList(Integer pageNo, Integer pageSize, FlowTaskDto flowTaskDto);
}

