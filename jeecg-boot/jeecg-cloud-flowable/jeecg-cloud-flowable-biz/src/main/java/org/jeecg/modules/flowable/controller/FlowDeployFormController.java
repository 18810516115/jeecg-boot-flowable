package org.jeecg.modules.flowable.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.flowable.entity.FlowDeployForm;
import org.jeecg.modules.flowable.service.IFlowDeployFormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import java.util.Arrays;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 流程实例关联表单
 * @Author: maoxy
 * @Date:   2022-04-11
 * @Version: V1.0
 */
@Tag(name="流程实例关联表单")
@RestController
@RequestMapping("/flowable/flowDeployForm")
@Slf4j
public class FlowDeployFormController extends JeecgController<FlowDeployForm, IFlowDeployFormService> {
    @Autowired
    private IFlowDeployFormService flowDeployFormService;

    /**
     * 分页列表查询
     *
     * @param flowDeployForm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @Operation(summary = "流程实例关联表单-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(FlowDeployForm flowDeployForm,
                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<FlowDeployForm> queryWrapper = QueryGenerator.initQueryWrapper(flowDeployForm, req.getParameterMap());
        Page<FlowDeployForm> page = new Page<FlowDeployForm>(pageNo, pageSize);
        IPage<FlowDeployForm> pageList = flowDeployFormService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     *   添加
     *
     * @param flowDeployForm
     * @return
     */
    @Operation(summary = "流程实例关联表单-添加")
    @PostMapping(value = "/add")
    @Transactional
    public Result<?> add(@RequestBody FlowDeployForm flowDeployForm) {
        flowDeployFormService.save(flowDeployForm);
        return Result.OK("添加成功！");
    }

    /**
     *  编辑
     *
     * @param flowDeployForm
     * @return
     */
    @Operation(summary = "流程实例关联表单-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody FlowDeployForm flowDeployForm) {
        flowDeployFormService.updateById(flowDeployForm);
        return Result.OK("编辑成功!");
    }

    /**
     *   通过id删除
     *
     * @param id
     * @return
     */
    @Operation(summary = "流程实例关联表单-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name="id",required=true) String id) {
        flowDeployFormService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     *  批量删除
     *
     * @param ids
     * @return
     */
    @Operation(summary = "流程实例关联表单-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
        this.flowDeployFormService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @Operation(summary = "流程实例关联表单-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
        FlowDeployForm flowDeployForm = flowDeployFormService.getById(id);
        if(flowDeployForm==null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(flowDeployForm);
    }

}
