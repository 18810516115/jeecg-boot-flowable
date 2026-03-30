package org.jeecg.modules.flowable.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.api.vo.flowable.SysDeptVo;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.flowable.convert.BpmProcessInstanceConvert;
import org.jeecg.modules.flowable.dto.FlowProcessInstancePageReqDto;
import org.jeecg.modules.flowable.dto.FlowStartDeptRespDTO;
import org.jeecg.modules.flowable.dto.FlowStartUserRespDTO;
import org.jeecg.modules.flowable.entity.FlowBusinessInstance;
import org.jeecg.modules.flowable.service.IFlowBusinessInstanceService;
import org.jeecg.modules.flowable.service.IFlowDefinitionService;
import org.jeecg.modules.flowable.service.IFlowInstanceService;
import org.jeecg.modules.flowable.utils.JsonUtils;
import org.jeecg.modules.flowable.utils.NumberUtils;
import org.jeecg.modules.flowable.vo.FlowTaskVo;
import org.jeecg.modules.flowable.vo.instance.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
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
    private static final String DEBOUNCE_PREFIX = "bpm:debounce:";
    private static final long DEBOUNCE_TIME = 3;

    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private IFlowInstanceService flowInstanceService;
    @Autowired
    private IFlowDefinitionService flowDefinitionService;
    @Autowired
    private IFlowBusinessInstanceService flowBusinessInstanceService;
    @Autowired
    private RedisUtil redisUtil;

    @Operation(summary = "分页查询我发起的流程实例列表")
    @GetMapping("/list")
    public Result<Page<HistoricProcessInstance>> list(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            FlowProcessInstancePageReqDto pageReqVO) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<HistoricProcessInstance> page = flowInstanceService.getProcessInstancePage(pageNo, pageSize, sysUser.getId(), pageReqVO);
        return Result.OK(page);
    }

    @Operation(summary = "分页查询所有流程实例列表")
    @GetMapping("/managerPage")
    public Result<Page<HistoricProcessInstance>> managerPage(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            FlowProcessInstancePageReqDto pageReqVO) {
        Page<HistoricProcessInstance> page = flowInstanceService.getProcessInstancePage(pageNo, pageSize, null, pageReqVO);
        return Result.OK(page);
    }

    ///@Operation(summary = "列出流程实例")
    ///@DeleteMapping(value = "/queryListByInstanceId")
    public Result<List<Task>> queryListByInstanceId(@RequestParam String instanceId) {
        return Result.OK(flowInstanceService.queryListByInstanceId(instanceId));
    }

    /**
     * 提交申请 启动流程
     */
    @Operation(summary = "提交申请 启动流程。")
    @RequestMapping(value = "/bizApply", method = RequestMethod.POST)
    public Result bizApply(@RequestBody @Validated FlowBusinessInstance businessInstance){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String key = DEBOUNCE_PREFIX + sysUser.getUsername() + businessInstance.getProcessKey() + businessInstance.getBusinessKey();

        // 检查key
        if (redisUtil.get(key) != null) {
            throw new JeecgBootException("操作过于频繁，请稍后再试");
        }

        // 设置防抖key
        redisUtil.set(key, "1", DEBOUNCE_TIME);

        flowInstanceService.bizApply(businessInstance);
        return Result.ok("提交审批成功");
    }

    /**
     * 1:激活,2:挂起
     * @param state
     * @param instanceId
     * @return
     */
    @Operation(summary = "激活或挂起流程实例")
    @PostMapping(value = "/updateState")
    public Result<String> updateState(@RequestParam(name = "state", required = true)  Integer state, @RequestParam(name = "instanceId", required = true)  String instanceId) {
        flowInstanceService.updateState(state,instanceId);
        return Result.OK();
    }

    @Operation(summary = "删除流程实例")
    @DeleteMapping(value = "/delete/{instanceIds}")
    public Result<String> delete(@PathVariable(name = "instanceIds", required = true) String[] instanceIds, @RequestParam(required = false) String deleteReason) {
        for (String instanceId : instanceIds) {
            flowInstanceService.delete(instanceId, deleteReason);
        }
        return Result.OK();
    }

    ///@GetMapping("/get")
    //////@Operation(summary = "获得指定流程实例", description = "在【流程详细】界面中，进行调用")
    //////@Parameter(name = "id", description = "流程实例的编号", required = true)
    public Result<BpmProcessInstanceRespVO> getProcessInstance(@RequestParam("id") String id) {
        HistoricProcessInstance processInstance = flowInstanceService.getHistoricProcessInstance(id);
        if (processInstance == null) {
            return Result.ok(null);
        }

        // 拼接返回
        ProcessDefinition processDefinition = flowDefinitionService.getProcessDefinition(processInstance.getProcessDefinitionId());

        FlowStartUserRespDTO startUser = null;
        LoginUser loginUser = sysBaseAPI.getUserById(processInstance.getStartUserId());
        BeanUtil.copyProperties(loginUser, startUser);

        FlowStartDeptRespDTO dept = null;
        if (startUser != null && startUser.getDeptId() != null) {
            SysDeptVo sysDeptVo = sysBaseAPI.getDeptById(startUser.getDeptId());
            BeanUtil.copyProperties(sysDeptVo, dept);
        }
        return Result.ok(BpmProcessInstanceConvert.INSTANCE.buildProcessInstance(processInstance, processDefinition, startUser, dept));
    }

    ///@DeleteMapping("/cancel-by-start-user")
    ///@Operation(summary = "用户取消流程实例", description = "取消发起的流程")
    public Result<String> cancelProcessInstanceByStartUser(@Valid @RequestBody BpmProcessInstanceCancelReqVO cancelReqVO) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        flowInstanceService.cancelProcessInstanceByStartUser(sysUser.getId(), cancelReqVO);
        return Result.OK();
    }

    //////@DeleteMapping("/cancel-by-admin")
    //////@Operation(summary = "管理员取消流程实例", description = "管理员撤回流程")
    public Result<String> cancelProcessInstanceByManager(@Valid @RequestBody BpmProcessInstanceCancelReqVO cancelReqVO) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        flowInstanceService.cancelProcessInstanceByAdmin(sysUser.getId(), cancelReqVO);
        return Result.OK();
    }

}
