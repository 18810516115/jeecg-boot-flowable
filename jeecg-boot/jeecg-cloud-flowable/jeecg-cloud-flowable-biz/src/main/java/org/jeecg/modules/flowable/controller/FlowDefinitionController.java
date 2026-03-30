package org.jeecg.modules.flowable.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.flowable.dto.*;
import org.jeecg.modules.flowable.dto.define.FlowProcessConfigReqDto;
import org.jeecg.modules.flowable.dto.define.NodeUserReqDto;
import org.jeecg.modules.flowable.service.IFlowDefinitionService;
import org.jeecg.modules.flowable.vo.process.ProcessNodeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/**
 * 流程定义管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("/flowable/definition")
@Tag(name = "流程定义管理")
public class FlowDefinitionController {
    @Autowired
    private IFlowDefinitionService flowDefinitionService;

    @Operation(summary = "分页查询流程定义列表")
    @GetMapping("/list")
    public Result<Page<FlowProcDefDto>> list(
            FlowProcDefDto flowProcDefDto,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<FlowProcDefDto> page = flowDefinitionService.list(pageNo, pageSize, flowProcDefDto);
        return Result.OK(page);
    }

    @Operation(summary = "保存流程设计器内的xml文件")
    @PostMapping("/save")
    public Result<String> save(@RequestBody FlowDeployDto dto) {
        return Result.OK(flowDefinitionService.saveBpmnModel(dto));
    }

    @Operation(summary = "获取流程定义的 BPMN XML")
    @GetMapping("/bpmnXml/{definitionId}")
    public Result<String> getBpmnXml(@PathVariable String definitionId) {
        String bpmnXml = flowDefinitionService.getBpmnXml(definitionId);
        return Result.OK("", bpmnXml);
    }

    @Operation(summary = "挂起流程定义")
    @PutMapping("/suspend/{definitionId}")
    public Result<Void> suspend(@PathVariable String definitionId) {
        flowDefinitionService.suspend(definitionId);
        return Result.OK();
    }

    @Operation(summary = "激活流程定义")
    @PutMapping("/activate/{definitionId}")
    public Result<Void> activate(@PathVariable String definitionId) {
        flowDefinitionService.activate(definitionId);
        return Result.OK();
    }

    @Operation(summary = "删除流程定义")
    @DeleteMapping("/delete/{deploymentId}")
    public Result<Void> delete(@PathVariable String deploymentId) {
        flowDefinitionService.delete(deploymentId);
        return Result.OK();
    }

    @Operation(summary = "读取图片文件")
    @GetMapping("/readImage/{deployId}")
    public void readImage(@PathVariable(value = "deployId") String deployId, HttpServletResponse response) {
        OutputStream os = null;
        BufferedImage image = null;
        try {
            image = ImageIO.read(flowDefinitionService.readImage(deployId));
            response.setContentType("image/png");
            os = response.getOutputStream();
            if (image != null) {
                ImageIO.write(image, "png", os);
            }
        } catch (Exception e) {
            e.printStackTrace();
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
     * 根据流程定义id启动流程实例
     * @param procDefId
     * @param variables 变量集合,json对象
     * @return
     */
    @Operation(summary = "发起流程")
    @PostMapping("/start/{procDefId}")
    public Result<String> startByProcDefId(@PathVariable(value = "procDefId") String procDefId, @RequestBody Map<String, Object> variables) {
        return Result.OK(flowDefinitionService.startProcessInstanceById(procDefId, variables));
    }

    @Operation(summary = "根据流程定义key启动流程实例")
    @PostMapping("/startByProcDefKey/{procDefKey}")
    public Result<String> startByProcDefKey(@PathVariable(value = "procDefKey") String procDefKey, @RequestBody Map<String, Object> variables) {
        return Result.OK(flowDefinitionService.startProcessInstanceByKey(procDefKey, variables));
    }

    /**
     * 获取节点审批信息
     * @param id
     * @return
     */
    @GetMapping("/getProcessNode")
    public Result<List<ProcessNodeVo>> getProcessNode(String id) {
        return Result.OK(flowDefinitionService.getProcessNode(id));
    }

    /**
     * 配置流程绑定的业务表单信息
     * @param flowProcessConfigReqDto
     * @return
     */
    @Operation(summary = "更新流程配置信息")
    @RequestMapping(value = "/updateProcesConfig", method = RequestMethod.POST)
    public Result<String> updateProcesConfig(FlowProcessConfigReqDto flowProcessConfigReqDto) {
        flowDefinitionService.updateProcesConfig(flowProcessConfigReqDto);
        return Result.OK("更新成功");
    }

    /**
     * 编辑节点分配用户
     *
     * @param nodeUserReqDto
     * @return
     */
    @RequestMapping(value = "/editNodeUser", method = RequestMethod.POST)
    public Result<String> editNodeUser(NodeUserReqDto nodeUserReqDto){
        flowDefinitionService.editNodeUser(nodeUserReqDto);
        return Result.OK("更新成功");
    }

    /**
     *
     * @param procDefId 流程定义id
     * @param currNodeId 当前节点定义id
     * @param procInstId 当前流程实例id
     * @return
     */
    @RequestMapping(value = "/getNextNode", method = RequestMethod.GET)
    @Operation(summary = "通过当前节点定义id获取下一个节点")
    public Result<ProcessNodeVo> getNextNode(String procDefId, String currNodeId, String procInstId) {
        ProcessNodeVo node = flowDefinitionService.getNextNode(procDefId, currNodeId, procInstId);
        return Result.ok(node);
    }

    /**
     *
     * @param nodeId 节点nodeId
     * @param tableName 表单名称
     * @param tableId 表单id
     * @return
     */
    @RequestMapping(value = "/getNode", method = RequestMethod.GET)
    @Operation(summary = "通过节点nodeId获取审批人")
    public Result<ProcessNodeVo> getNode(@RequestParam("nodeId") String nodeId, @RequestParam("tableName") String tableName, @RequestParam("tableId") String tableId) {
        ProcessNodeVo node = flowDefinitionService.getNode("", nodeId, tableName, tableId);
        return Result.ok(node);
    }

}
