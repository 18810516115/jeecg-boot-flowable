package org.jeecg.modules.flowable.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.shiro.SecurityUtils;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ProcessDefinition;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.api.vo.flowable.SysCategoryVo;
import org.jeecg.common.api.vo.flowable.SysDeptVo;
import org.jeecg.common.api.vo.flowable.SysUserVo;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.flowable.dto.BpmCategoryDO;
import org.jeecg.modules.flowable.dto.FlowStartDeptRespDTO;
import org.jeecg.modules.flowable.dto.FlowStartUserRespDTO;
import org.jeecg.modules.flowable.entity.FlowForm;
import org.jeecg.modules.flowable.service.IFlowDefinitionService;
import org.jeecg.modules.flowable.service.IFlowFormService;
import org.jeecg.modules.flowable.service.IFlowModelService;
import org.jeecg.modules.flowable.utils.CollectionUtils;
import org.jeecg.modules.flowable.vo.model.*;
import org.jeecg.modules.flowable.vo.model.simple.BpmSimpleModelNodeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Stream;
import org.jeecg.modules.flowable.convert.BpmModelConvert;
import static org.jeecg.modules.flowable.utils.CollectionUtils.convertSet;
import static org.jeecg.modules.flowable.utils.CollectionUtils.convertMap;
import static org.jeecg.modules.flowable.utils.CollectionUtils.convertSetByFlatMap;

@Tag(name = "管理后台 - 流程模型")
@RestController
@RequestMapping("/flowable/model")
@Validated
public class FlowModelController {

    @Autowired
    ISysBaseAPI sysBaseAPI;

    @Autowired
    private IFlowModelService modelService;

    @Autowired
    private IFlowFormService formService;

    @Autowired
    private IFlowDefinitionService flowDefinitionService;

    @GetMapping("/list")
    @Operation(summary = "获得模型分页")
    @Parameter(name = "name", description = "模型名称", example = "")
    public Result<Page<BpmModelRespVO>> getModelList(@RequestParam(defaultValue = "1") Integer pageNo,
                                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                                     @RequestParam(value = "name", required = false) String name) {
        // 构建分页结果
        Page<BpmModelRespVO> modelRespPage = new Page<>(pageNo, pageSize, 0);
        Page<Model> modelPage = modelService.getModelList(pageNo, pageSize, name);
        if (CollUtil.isEmpty(modelPage.getRecords())) {
            modelRespPage.setRecords(Collections.emptyList());
            modelRespPage.setTotal(0);
            return Result.ok(modelRespPage);
        }

        List<Model> list = modelPage.getRecords();
        // 获得 Form 表单
        Set<String> formIds = convertSet(list, model -> {
            BpmModelMetaInfoVO metaInfo = BpmModelConvert.INSTANCE.parseMetaInfo(model);
            return metaInfo != null ? metaInfo.getFormId() : null;
        });
        Map<String, FlowForm> formMap = formService.getFormMap(formIds);
        // 获得 Category Map
        Map<String, BpmCategoryDO> categoryMap = getCategoryMap(convertSet(list, Model::getCategory));
        // 获得 Deployment Map
        Map<String, Deployment> deploymentMap = flowDefinitionService.getDeploymentMap(convertSet(list, Model::getDeploymentId));
        // 获得 ProcessDefinition Map
        List<ProcessDefinition> processDefinitions = flowDefinitionService.getProcessDefinitionListByDeploymentIds(deploymentMap.keySet());
        Map<String, ProcessDefinition> processDefinitionMap = convertMap(processDefinitions, ProcessDefinition::getDeploymentId);
        // 获得 User Map、Dept Map
        Set<String> userIds = convertSetByFlatMap(list, model -> {
            BpmModelMetaInfoVO metaInfo = BpmModelConvert.INSTANCE.parseMetaInfo(model);
            return metaInfo != null ? metaInfo.getStartUserIds().stream() : Stream.empty();
        });
        Map<String, FlowStartUserRespDTO> userMap = getUserMap(userIds);
        Set<String> deptIds = convertSetByFlatMap(list, model -> {
            BpmModelMetaInfoVO metaInfo = BpmModelConvert.INSTANCE.parseMetaInfo(model);
            return metaInfo != null && metaInfo.getStartDeptIds() != null ? metaInfo.getStartDeptIds().stream() : Stream.empty();
        });
        Map<String, FlowStartDeptRespDTO> deptMap = getDeptMap(deptIds);
        List<BpmModelRespVO> bpmModelRespVOList = BpmModelConvert.INSTANCE.buildModelList(list, formMap, categoryMap, deploymentMap, processDefinitionMap, userMap, deptMap);
        modelRespPage.setRecords(bpmModelRespVOList);
        modelRespPage.setTotal(modelPage.getTotal());
        return Result.ok(modelRespPage);
    }

    @GetMapping("/get")
    @Operation(summary = "获得模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public Result<BpmModelRespVO> getModel(@RequestParam("id") String id) {
        Model model = modelService.getModel(id);
        if (model == null) {
            return null;
        }
        byte[] bpmnBytes = modelService.getModelBpmnXML(id);
        return Result.ok(BpmModelConvert.INSTANCE.buildModel(model, bpmnBytes));
    }

    @PostMapping("/create")
    @Operation(summary = "新建模型")
    public Result<String> createModel(@Valid @RequestBody BpmModelSaveReqVO createRetVO) {
        return Result.ok(modelService.createModel(createRetVO));
    }

    @PutMapping("/update")
    @Operation(summary = "修改模型")
    public Result<String> updateModel(@Valid @RequestBody BpmModelSaveReqVO modelVO) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        modelService.updateModel(sysUser.getId(), modelVO);
        return Result.OK();
    }

    @PutMapping("/update-sort-batch")
    @Operation(summary = "批量修改模型排序")
    @Parameter(name = "ids", description = "编号数组", required = true, example = "1,2,3")
    public Result<String> updateModelSortBatch(@RequestParam("ids") List<String> ids) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        modelService.updateModelSortBatch(sysUser.getId(), ids);
        return Result.OK();
    }

    @PostMapping("/deploy")
    @Operation(summary = "部署模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public Result<String> deployModel(@RequestParam("id") String id) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        modelService.deployModel(sysUser.getId(), id);
        return Result.OK();
    }

    @PutMapping("/update-state")
    @Operation(summary = "修改模型的状态", description = "实际更新的部署的流程定义的状态")
    public Result<String> updateModelState(@Valid @RequestBody BpmModelUpdateStateReqVO reqVO) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        modelService.updateModelState(sysUser.getId(), reqVO.getId(), reqVO.getState());
        return Result.OK();
    }

    @Deprecated
    @PutMapping("/update-bpmn")
    @Operation(summary = "修改模型的 BPMN")
    public Result<String> updateModelBpmn(@Valid @RequestBody BpmModeUpdateBpmnReqVO reqVO) {
        modelService.updateModelBpmnXml(reqVO.getId(), reqVO.getBpmnXml());
        return Result.OK();
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public Result<String> deleteModel(@RequestParam("id") String id) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        modelService.deleteModel(sysUser.getId(), id);
        return Result.OK();
    }

    @DeleteMapping("/clean")
    @Operation(summary = "清理模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public Result<String> cleanModel(@RequestParam("id") String id) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        modelService.cleanModel(sysUser.getId(), id);
        return Result.OK();
    }

    /**
     * 获得流程分类 Map，基于指定编码
     *
     * @param codes 编号数组
     * @return 流程分类 Map
     */
    private Map<String, BpmCategoryDO> getCategoryMap(Collection<String> codes) {
        List<BpmCategoryDO> bpmCategoryDoList = new ArrayList<>();
        List<SysCategoryVo> sysCategoryVoList = sysBaseAPI.getAllCategory();
        for(SysCategoryVo sysCategoryVo: sysCategoryVoList){
            if(!codes.contains(sysCategoryVo.getCode())) {
                BpmCategoryDO bpmCategoryDO = new BpmCategoryDO();
                BeanUtil.copyProperties(sysCategoryVo, bpmCategoryDO);
                bpmCategoryDoList.add(bpmCategoryDO);
            }
        }
        return convertMap(bpmCategoryDoList, BpmCategoryDO::getCode);
    }

    /**
     * 获得用户 Map
     *
     * @param ids 用户编号数组
     * @return 用户 Map
     */
    private Map<String, FlowStartUserRespDTO> getUserMap(Collection<String> ids) {
        List<SysUserVo> allUsers = sysBaseAPI.getAllUser();
        List<FlowStartUserRespDTO> users = new ArrayList<>();
        for(SysUserVo sysUserVo: allUsers){
            if(ids.contains(sysUserVo.getId())) {
                FlowStartUserRespDTO flowStartUserRespDTO = new FlowStartUserRespDTO();
                BeanUtil.copyProperties(sysUserVo, flowStartUserRespDTO);
                users.add(flowStartUserRespDTO);
            }
        }
        return CollectionUtils.convertMap(users, FlowStartUserRespDTO::getId);
    }

    /**
     * 获得指定编号的部门 Map
     *
     * @param ids 部门编号数组
     * @return 部门 Map
     */
    private Map<String, FlowStartDeptRespDTO> getDeptMap(Collection<String> ids) {
        List<SysDeptVo> allDepts = sysBaseAPI.getAllDept();
        List<FlowStartDeptRespDTO> list = new ArrayList<>();
        for(SysDeptVo sysDeptVo: allDepts) {
            FlowStartDeptRespDTO flowStartDeptRespDTO = new FlowStartDeptRespDTO();
            BeanUtil.copyProperties(sysDeptVo, flowStartDeptRespDTO);
            list.add(flowStartDeptRespDTO);
        }
        return CollectionUtils.convertMap(list, FlowStartDeptRespDTO::getId);
    }
}
