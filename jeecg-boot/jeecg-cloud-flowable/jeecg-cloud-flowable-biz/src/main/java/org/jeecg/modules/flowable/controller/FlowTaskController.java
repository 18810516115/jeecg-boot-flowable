package org.jeecg.modules.flowable.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.UserTask;
import org.jeecg.modules.flowable.dto.FlowNextDto;
import org.jeecg.modules.flowable.dto.FlowResultDto;
import org.jeecg.modules.flowable.dto.FlowTaskDto;
import org.jeecg.modules.flowable.dto.FlowViewerDto;
import org.jeecg.modules.flowable.service.IFlowTaskService;
import org.jeecg.modules.flowable.vo.FlowQueryVo;
import org.jeecg.modules.flowable.vo.FlowTaskVo;
import org.jeecg.modules.flowable.vo.task.UserTaskVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;
import org.jeecg.common.api.vo.Result;

/**
 * <p>工作流任务管理<p>
 *
 * @author Tony
 * @date 2021-04-03
 */
@Slf4j
@Tag(name = "工作流流程任务管理")
@RestController
@RequestMapping("/flowable/task")
public class FlowTaskController {
    @Autowired
    private IFlowTaskService flowTaskService;

    @Operation(summary = "所有的流程任务")
    @GetMapping(value = "/allProcess")
    public Result allProcess(@RequestParam(name="pageNo",defaultValue="1")Integer pageNo,
                             @RequestParam(name="pageSize",defaultValue="10")Integer pageSize,
                             FlowTaskDto flowTaskDto) {
        return flowTaskService.allProcess(pageNo, pageSize, flowTaskDto);
    }

    @Operation(summary = "我发起的流程")
    @GetMapping(value = "/myProcess")
    public Result<Page<FlowTaskDto>> myProcess(FlowQueryVo queryVo) {
        return Result.ok(flowTaskService.myProcess(queryVo));
    }

    @Operation(summary = "取消申请")
    @PostMapping(value = "/stopProcess")
    public Result<String> stopProcess(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.stopProcess(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "撤回流程")
    @PostMapping(value = "/revokeProcess")
    public Result<String> revokeProcess(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.revokeProcess(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "获取待办列表")
    @GetMapping(value = "/todoList")
    public Result<Page<FlowTaskDto>> todoList(FlowQueryVo queryVo) {
        return Result.ok(flowTaskService.todoList(queryVo));
    }

    @Operation(summary = "获取待签列表")
    @GetMapping(value = "/claimList")
    public Result<Page<FlowTaskDto>> claimList(@RequestParam Integer pageNo, @RequestParam Integer pageSize, FlowTaskDto flowTaskDto) {
        return Result.ok(flowTaskService.claimList(pageNo, pageSize, flowTaskDto));
    }

    @Operation(summary = "获取已办任务")
    @GetMapping(value = "/finishedList")
    public Result<Page<FlowTaskDto>> finishedList(FlowQueryVo queryVo) {
        return Result.ok(flowTaskService.finishedList(queryVo));
    }

    @Operation(summary = "流程历史流转记录")
    @GetMapping(value = "/flowRecord")
    public Result<Map<String, Object>> flowRecord(String procInsId, String deployId) {
        return Result.ok(flowTaskService.flowRecord(procInsId, deployId));
    }

    @Operation(summary = "根据任务ID查询挂载的表单信息")
    @GetMapping(value = "/getTaskForm")
    public Result<String> getTaskForm(String taskId) {
        return Result.ok(flowTaskService.getTaskForm(taskId));
    }

    @Operation(summary = "流程初始化表单")
    @GetMapping(value = "/flowFormData")
    public Result<String> flowFormData(String deployId) {
        return Result.ok(flowTaskService.flowFormData(deployId));
    }

    @Operation(summary = "获取流程变量")
    @GetMapping(value = "/processVariables/{taskId}")
    public Result<Map<String, Object>> processVariables(@PathVariable(value = "taskId") String taskId) {
        return Result.ok(flowTaskService.processVariables(taskId));
    }

    @Operation(summary = "审批任务")
    @PostMapping(value = "/complete")
    public Result<String> complete(@RequestBody FlowTaskVo flowTaskVo) {
        FlowResultDto flowResultDto = flowTaskService.complete(flowTaskVo);
        if(flowResultDto.getStatus().equals("success")){
            return Result.OK(flowResultDto.getContent());
        }
        return Result.error(flowResultDto.getContent());
    }

    @Operation(summary = "驳回任务")
    @PostMapping(value = "/reject")
    public Result<String> taskReject(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.taskReject(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "退回任务")
    @PostMapping(value = "/return")
    public Result<String> taskReturn(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.taskReturn(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "获取所有可回退的节点")
    @PostMapping(value = "/returnList")
    public Result<List<UserTask>> findReturnTaskList(@RequestBody FlowTaskVo flowTaskVo) {
        return Result.ok(flowTaskService.findReturnTaskList(flowTaskVo));
    }

    @Operation(summary = "删除任务")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.deleteTask(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "认领/签收任务")
    @PostMapping(value = "/claim")
    public Result<String> claim(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.claim(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "取消认领/签收任务")
    @PostMapping(value = "/unClaim")
    public Result<String> unClaim(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.unClaim(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "委派任务")
    @PostMapping(value = "/delegateTask")
    public Result<String> delegate(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.delegateTask(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "任务归还")
    @PostMapping(value = "/resolveTask")
    public Result<String> resolveTask(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.resolveTask(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "转办任务")
    @PostMapping(value = "/assignTask")
    public Result<String> assign(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.assignTask(flowTaskVo);
        return Result.OK();
    }

    @Operation(summary = "加签任务")
    @PostMapping(value = "/addSign")
    public Result addSignTask(@RequestBody FlowTaskVo taskVo) {
        flowTaskService.addSignTask(taskVo);
        return Result.OK("加签任务成功");
    }

    @PostMapping(value = "/addMultiInstanceExecution")
    @Operation(summary = "多实例加签")
    public Result<String> addMultiInstanceExecution(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.addMultiInstanceExecution(flowTaskVo);
        return Result.ok("加签成功");
    }

    @PostMapping(value = "/deleteMultiInstanceExecution")
    @Operation(summary = "多实例减签")
    public Result<String> deleteMultiInstanceExecution(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.deleteMultiInstanceExecution(flowTaskVo);
        return Result.ok("减签成功");
    }

    @Operation(summary = "获取用户任务节点,作为跳转任务使用")
    @PostMapping(value = "/userTask")
    public Result<List<UserTaskVo>> userTaskList(@RequestBody FlowTaskVo flowTaskVo) {
        return Result.ok(flowTaskService.userTaskList(flowTaskVo));
    }

    @Operation(summary = "获取下一节点")
    @PostMapping(value = "/nextFlowNode")
    public Result getNextFlowNode(@RequestBody FlowTaskVo flowTaskVo) {
        return Result.ok(flowTaskService.getNextFlowNode(flowTaskVo));
    }

    @Operation(summary = "获取下一节点的通用同意拒绝排它网关")
    @PostMapping(value = "/nextApprovedEG")
    public Result nextApprovedEG(@RequestParam(name="taskId",required=true) String taskId) {
        return Result.OK(flowTaskService.getNextApprovedExclusiveGateway(taskId));
    }

    /**
     * 生成流程图
     *
     * @param processId 任务ID
     */
    @GetMapping("/diagram/{processId}")
    public Result<String> genProcessDiagram(HttpServletResponse response, @PathVariable("processId") String processId) {
        InputStream inputStream = flowTaskService.diagram(processId);
        OutputStream os = null;
        BufferedImage image = null;
        try {
            image = ImageIO.read(inputStream);
            response.setContentType("image/png");
            os = response.getOutputStream();
            if (image != null) {
                ImageIO.write(image, "png", os);
            }
            return Result.OK();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        } finally {
            try {
                if (os != null) {
                    os.flush();
                    os.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 获取流程执行节点
     *
     * @param procInsId 流程实例编号
     * @param procInsId 任务执行编号
     */
    @GetMapping("/flowViewer/{procInsId}/{executionId}")
    public Result<List<FlowViewerDto>> getFlowViewer(@PathVariable("procInsId") String procInsId, @PathVariable("executionId") String executionId) {
        return Result.ok(flowTaskService.getFlowViewer(procInsId, executionId));
    }

    /**
     * 生成流程图
     *
     * @param procInsId 任务ID
     */
    @RequestMapping("/flowViewer/{procInsId}")
    public Result<List<FlowViewerDto>> getFlowViewer(@PathVariable("procInsId") String procInsId) {
        return Result.ok(flowTaskService.getFlowViewer(procInsId));
    }

    /**
     * 流程节点信息
     *
     * @param procInsId 流程实例id
     * @return
     */
    @GetMapping("/flowXmlAndNode")
    public Result<Map<String, Object>> flowXmlAndNode(@RequestParam(value = "procInsId", required = false) String procInsId, @RequestParam(value = "deployId", required = false) String deployId) {
        return Result.ok(flowTaskService.flowXmlAndNode(procInsId, deployId));
    }

    /**
     * 流程节点表单
     *
     * @param taskId 流程任务编号
     * @return
     */
    @GetMapping("/flowTaskForm")
    public Result<Map<String, Object>> flowTaskForm(@RequestParam(value = "taskId", required = false) String taskId) throws Exception {
        return Result.ok(flowTaskService.flowTaskForm(taskId));
    }

    /**
     * 流程节点信息
     *
     * @param procInsId 流程实例编号
     * @param elementId 流程节点编号
     * @return
     */
    @GetMapping("/flowTaskInfo")
    public Result<FlowTaskDto> flowTaskInfo(@RequestParam(value = "procInsId") String procInsId, @RequestParam(value = "elementId") String elementId){
        return Result.ok(flowTaskService.flowTaskInfo(procInsId,elementId));
    }

    /**
     * 自定义流程扩展属性可以用于页面的动态逻辑，判断当前节点是否具有某些权限
     * 如果流程已经结束，或者流程不在当前节点处理人，则返回空 网友peter提供的功能
     *
     * @param procInsId
     * @return
     */
    @Operation(summary = "根据procInsId获取节扩展点属性")
    @GetMapping("/getFlowProperties/{procInsId}")
    public Result<Map<String, Object>> getFlowProperties(@PathVariable String procInsId) {
        return Result.ok(flowTaskService.getFlowProperties(procInsId));
    }

    /**
     * 任务前加签 （如果多次加签只能显示第一次前加签的处理人来处理任务）
     * 多个加签人处理完毕任务之后又流到自己这里
     * @param flowTaskVo
     * @return
     */
    @Operation(summary = "向前加签")
    @PostMapping(value = "/addTasksBefore")
    public Result addTasksBefore(@RequestBody FlowTaskVo flowTaskVo) {
        flowTaskService.delegateTask(flowTaskVo);
        return Result.OK("向前加签成功");
    }

    /**
     * 自定义业务使用
     * 判断是否是第一个发起人节点，目前只针对退回，驳回情况进行处理
     * @param dataId, variables 参数
     * @return
     */
    @Operation(summary = "是否是第一个发起人节点")
    @PostMapping(value = "/isFirstInitiator/{dataId}")
    public Result isFirstInitiator(@PathVariable(value = "dataId") String dataId,
                                   @RequestBody Map<String, Object> variables) {

        String sRevokeOrReject = (String) variables.get("actStatus");
        String processInstanceId = (String) variables.get("processInstanceId");
        return Result.OK(flowTaskService.isFirstInitiator(processInstanceId, sRevokeOrReject));
    }

}
