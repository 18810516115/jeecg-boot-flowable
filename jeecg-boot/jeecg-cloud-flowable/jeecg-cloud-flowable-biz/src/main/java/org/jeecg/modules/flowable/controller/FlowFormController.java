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
import org.jeecg.modules.flowable.entity.FlowForm;
import org.jeecg.modules.flowable.service.IFlowFormService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;

/**
 * 工作台-流程业务关联表管理
 *
 * @Description: form
 * @Author: jeecg-boot
 * @Date: 2023-06-14
 * @Version: V1.0
 */
@Slf4j
@Tag(name = "工作台-流程业务关联表管理")
@RestController
@RequestMapping("/flowable/form")
public class FlowFormController extends JeecgController<FlowForm, IFlowFormService> {
    @Autowired
    private IFlowFormService flowFormService;

    /**
     * 分页列表查询
     *
     * @param flowForm
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @Operation(summary = "业务表单-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(FlowForm flowForm,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
        QueryWrapper<FlowForm> queryWrapper = QueryGenerator.initQueryWrapper(flowForm, req.getParameterMap());
        Page<FlowForm> page = new Page<FlowForm>(pageNo, pageSize);
        IPage<FlowForm> pageList = flowFormService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param flowForm
     * @return
     */
    @Operation(summary = "业务表单-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody FlowForm flowForm) {
        flowFormService.save(flowForm);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param flowForm
     * @return
     */
    @Operation(summary = "业务表单-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<?> edit(@RequestBody FlowForm flowForm) {
        flowFormService.updateById(flowForm);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @Operation(summary = "业务表单-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        flowFormService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @Operation(summary = "业务表单-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        flowFormService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @Operation(summary = "业务表单-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        FlowForm flowForm = flowFormService.getById(id);
        return Result.OK(flowForm);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param actTable
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, FlowForm actTable) {
        return super.exportXls(request, actTable, FlowForm.class, "actTable");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, FlowForm.class);
    }


}
