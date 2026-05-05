package com.ruoyi.web.controller.scm;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.ScmSalesOrder;
import com.ruoyi.system.service.IScmSalesOrderService;

/**
 * 销售订单管理
 */
@RestController
@RequestMapping("/scm/sales")
public class ScmSalesOrderController extends BaseController
{
    @Autowired
    private IScmSalesOrderService salesOrderService;

    @PreAuthorize("@ss.hasPermi('scm:sales:list')")
    @GetMapping("/list")
    public TableDataInfo list(ScmSalesOrder salesOrder)
    {
        startPage();
        List<ScmSalesOrder> list = salesOrderService.selectScmSalesOrderList(salesOrder);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('scm:sales:export')")
    @Log(title = "销售订单管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ScmSalesOrder salesOrder)
    {
        List<ScmSalesOrder> list = salesOrderService.selectScmSalesOrderList(salesOrder);
        ExcelUtil<ScmSalesOrder> util = new ExcelUtil<ScmSalesOrder>(ScmSalesOrder.class);
        util.exportExcel(response, list, "销售订单数据");
    }

    @PreAuthorize("@ss.hasPermi('scm:sales:query')")
    @GetMapping(value = "/{salesId}")
    public AjaxResult getInfo(@PathVariable Long salesId)
    {
        return success(salesOrderService.selectScmSalesOrderById(salesId));
    }

    @PreAuthorize("@ss.hasPermi('scm:sales:add')")
    @Log(title = "销售订单管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ScmSalesOrder salesOrder)
    {
        salesOrder.setCreateBy(getUsername());
        return toAjax(salesOrderService.insertScmSalesOrder(salesOrder));
    }

    @PreAuthorize("@ss.hasPermi('scm:sales:edit')")
    @Log(title = "销售订单管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ScmSalesOrder salesOrder)
    {
        salesOrder.setUpdateBy(getUsername());
        return toAjax(salesOrderService.updateScmSalesOrder(salesOrder));
    }

    @PreAuthorize("@ss.hasPermi('scm:sales:remove')")
    @Log(title = "销售订单管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{salesIds}")
    public AjaxResult remove(@PathVariable Long[] salesIds)
    {
        return toAjax(salesOrderService.deleteScmSalesOrderByIds(salesIds));
    }

    @PreAuthorize("@ss.hasPermi('scm:sales:audit')")
    @Log(title = "销售订单审核通过", businessType = BusinessType.UPDATE)
    @PutMapping("/approve/{salesId}")
    public AjaxResult approve(@PathVariable Long salesId)
    {
        return toAjax(salesOrderService.approveSalesOrder(salesId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('scm:sales:audit')")
    @Log(title = "销售订单驳回", businessType = BusinessType.UPDATE)
    @PutMapping("/reject/{salesId}")
    public AjaxResult reject(@PathVariable Long salesId)
    {
        return toAjax(salesOrderService.rejectSalesOrder(salesId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('scm:sales:lock')")
    @Log(title = "销售订单锁库", businessType = BusinessType.UPDATE)
    @PutMapping("/lock/{salesId}")
    public AjaxResult lock(@PathVariable Long salesId)
    {
        return toAjax(salesOrderService.lockSalesOrder(salesId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('scm:sales:ship')")
    @Log(title = "销售订单发货", businessType = BusinessType.UPDATE)
    @PutMapping("/ship")
    public AjaxResult ship(@RequestBody ScmSalesOrder salesOrder)
    {
        return toAjax(salesOrderService.shipSalesOrder(salesOrder, getUsername()));
    }
}
