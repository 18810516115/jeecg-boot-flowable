package org.jeecg.modules.flowable.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.flowable.dto.*;
import org.jeecg.modules.flowable.service.IFlowDefinitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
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
     * 根据业务数据Id启动流程实例
     * @param dataId
     * @param deployFormId
     * @param variables 变量集合
     * @return
     */
    @Operation(summary = "根据业务数据Id启动流程实例")
    @PostMapping("/startByDataId/{dataId}/{selectFlowId}/{serviceName}")
    public Result startByDataId(@PathVariable(value = "dataId") String dataId,
                                @PathVariable(value = "deployFormId") String deployFormId,
                                @RequestBody Map<String, Object> variables) {
        variables.put("dataId", dataId);
        return Result.OK(flowDefinitionService.startProcessInstanceByDataId(dataId, deployFormId, variables));
    }

}
