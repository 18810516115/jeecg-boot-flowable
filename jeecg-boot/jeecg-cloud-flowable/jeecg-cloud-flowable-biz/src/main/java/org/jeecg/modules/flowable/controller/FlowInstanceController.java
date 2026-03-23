package org.jeecg.modules.flowable.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.task.api.Task;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.flowable.dto.FlowProcessInstancePageReqDto;
import org.jeecg.modules.flowable.service.IFlowInstanceService;
import org.jeecg.modules.flowable.vo.FlowTaskVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 流程定义管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/flowable/instance")
@Tag(name = "流程实例管理")
public class FlowInstanceController {

    @Autowired
    private IFlowInstanceService flowInstanceService;

    @Operation(summary = "分页查询流程实例列表")
    @GetMapping("/list")
    public Result<Page<HistoricProcessInstance>> list(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            FlowProcessInstancePageReqDto pageReqVO) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<HistoricProcessInstance> page = flowInstanceService.getProcessInstancePage(pageNo, pageSize, sysUser.getId(), pageReqVO);
        return Result.OK(page);
    }

    @Operation(summary = "根据流程定义id启动流程实例")
    @PostMapping("/startBy/{procDefId}")
    public Result<String> startById(@PathVariable(value = "procDefId") String procDefId, @RequestBody Map<String, Object> variables) {
        return Result.OK(flowInstanceService.startProcessInstanceById(procDefId, variables));
    }

    /**
     * 1:激活,2:挂起
     * @param state
     * @param instanceId
     * @return
     */
    @Operation(summary = "激活或挂起流程实例")
    @PostMapping(value = "/updateState")
    public Result updateState(@RequestParam(name = "state", required = true)  Integer state, @RequestParam(name = "instanceId", required = true)  String instanceId) {
        flowInstanceService.updateState(state,instanceId);
        return Result.OK();
    }

    @Operation(summary = "删除流程实例")
    @DeleteMapping(value = "/delete/{instanceIds}")
    public Result delete(@PathVariable(name = "instanceIds", required = true) String[] instanceIds, @RequestParam(required = false) String deleteReason) {
        for (String instanceId : instanceIds) {
            flowInstanceService.delete(instanceId,deleteReason);
        }
        return Result.OK();
    }

}
