package org.jeecg.modules.flowable.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskInfo;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.flowable.dto.FlowNextDto;
import org.jeecg.modules.flowable.dto.FlowResultDto;
import org.jeecg.modules.flowable.dto.FlowTaskDto;
import org.jeecg.modules.flowable.dto.FlowViewerDto;
import org.jeecg.modules.flowable.vo.FlowTaskVo;
import org.jeecg.modules.flowable.vo.FlowQueryVo;
import org.jeecg.modules.flowable.vo.task.BpmTaskRespVO;
import org.jeecg.modules.flowable.vo.task.UserTaskVo;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Tony
 * @date 2021-04-03 14:42
 */
public interface IFlowTaskService {

    /**
     * 所有流程任务
     * @param pageNo
     * @param pageSize
     * @param flowTaskDto
     * @return
     */
    Result allProcess(Integer pageNo, Integer pageSize, FlowTaskDto flowTaskDto);

    /**
     * 流程历史当前记录信息
     * add by nbacheng
     * @param  procInsId 流程实例Id
     * @return
     */
    Map<String, Object> currentFlowRecord(String procInsId);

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
     * 加签任务
     *
     * @param flowTaskVo
     * @return
     */
    void addSignTask(FlowTaskVo flowTaskVo);

    /**
     * 任务前加签 （如果多次加签只能显示第一次前加签的处理人来处理任务）
     * 多个加签人处理完毕任务之后又流到自己这里
     *
     * @param assignee          受让人
     * @param description       描述
     * @param assignees 被加签人
     */
    void addTasksBefore(FlowTaskVo flowTaskVo, TaskEntityImpl taskEntity, String assignee, Set<String> assignees, String description);

    /**
     * 任务后加签（加签人自己自动审批完毕加签多个人处理任务）
     *
     * @param assignee          受让人
     * @param description       描述
     * @param assignees 被加签人
     */
    void addTasksAfter(FlowTaskVo flowTaskVo, TaskEntityImpl taskEntity, String assignee, Set<String> assignees, String description);

    /**
     * 添加任务
     *
     * @param assignee          受让人
     * @param description       描述
     * @param assignees 被加签人
     * @param flag  true向后加签  false向前加签
     */
    void addTask(FlowTaskVo flowTaskVo, TaskEntityImpl taskEntity, String assignee, Set<String> assignees, String description, Boolean flag);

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
     * @param flowTaskVo
     * @return
     */
    FlowNextDto getNextFlowNode(FlowTaskVo flowTaskVo);

    FlowNextDto getNextFlowNode(String taskId, Map<String, Object> values);

    /**
     * 获取下个节点信息,对排它网关的通用同意拒绝做特殊处理
     *
     * @param taskId
     * @return
     */
    boolean getNextApprovedExclusiveGateway(String taskId);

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

    /**
     * 将指定流程实例的、进行中的流程任务，移动到结束节点
     *
     * @param processInstanceId 流程编号
     * @param reason 原因
     */
    void moveTaskToEnd(String processInstanceId, String reason);

    /**
     * 根据条件查询正在进行中的任务
     *
     * @param processInstanceId 流程实例编号，不允许为空
     * @param assigned          是否分配了审批人，允许空
     * @param taskDefineKey     任务定义 Key，允许空
     */
    List<Task> getRunningTaskListByProcessInstanceId(String processInstanceId, Boolean assigned, String taskDefineKey);

    /**
     * 处理 Task 取消事件，目前是更新它的状态为已取消
     *
     * @param taskId 任务的编号
     */
    void processTaskCanceled(String taskId);

    /**
     * 获取任务
     *
     * @param id 任务编号
     * @return 任务
     */
    Task getTask(String id);

    /**
     * 获得指定流程实例的活动实例列表
     *
     * @param processInstanceId 流程实例的编号
     * @return 活动实例列表
     */
    List<HistoricActivityInstance> getActivityListByProcessInstanceId(String processInstanceId);

    /**
     * 获得指定流程实例的流程任务列表，包括所有状态的
     *
     * @param processInstanceId 流程实例的编号
     * @param asc               是否升序
     * @return 流程任务列表
     */
    List<HistoricTaskInstance> getTaskListByProcessInstanceId(String processInstanceId, Boolean asc);

    /**
     * 获得用户（待办）的任务：
     * 1. 根据 taskId 查询待办任务
     * 2. 如果任务不存在（或者已审核），获取指定流程下，首个需要处理任务
     *
     * @param userId 用户编号
     * @param taskId 任务编号
     * @param processInstanceId 流程实例编号
     * @return 待办任务
     */
    BpmTaskRespVO getTodoTask(String userId, String taskId, String processInstanceId);

    /**
     * 获取指定任务的子任务列表（多层）
     *
     * @param parentTaskId 父任务 ID
     * @param tasks 任务列表
     * @return 子任务列表
     */
    <T extends TaskInfo> List<T> getAllChildrenTaskListByParentTaskId(String parentTaskId, List<T> tasks);

    /**
     * 获取历史任务
     *
     * @param id 任务编号
     * @return 历史任务
     */
    HistoricTaskInstance getHistoricTask(String id);

    /**
     * 校验任务是否存在，并且是否是分配给自己的任务
     *
     * @param userId 用户 id
     * @param taskId task id
     */
    Task validateTask(String userId, String taskId);

    /**
     * 用户任务列表,作为跳转任务使用
     *
     * @param flowTaskVo
     * @return
     */
    List<UserTaskVo> userTaskList(FlowTaskVo flowTaskVo);

    Map<String, Object> getFlowProperties(String procInsId);

    /**
     * 判断当前节点是否是第一个发起人节点(目前只针对驳回、撤回和退回操作)
     *
     * @param processInstanceId,  actStatusType
     */
    boolean isFirstInitiator(String processInstanceId, String actStatusType);
}

