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
import com.ruoyi.system.domain.ScmPurchaseOrder;
import com.ruoyi.system.service.IScmPurchaseOrderService;

/**
 * 采购单管理
 */
@RestController
@RequestMapping("/scm/purchase")
public class ScmPurchaseOrderController extends BaseController
{
    @Autowired
    private IScmPurchaseOrderService purchaseOrderService;

    @PreAuthorize("@ss.hasPermi('scm:purchase:list')")
    @GetMapping("/list")
    public TableDataInfo list(ScmPurchaseOrder purchaseOrder)
    {
        startPage();
        List<ScmPurchaseOrder> list = purchaseOrderService.selectScmPurchaseOrderList(purchaseOrder);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:export')")
    @Log(title = "采购单管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ScmPurchaseOrder purchaseOrder)
    {
        List<ScmPurchaseOrder> list = purchaseOrderService.selectScmPurchaseOrderList(purchaseOrder);
        ExcelUtil<ScmPurchaseOrder> util = new ExcelUtil<ScmPurchaseOrder>(ScmPurchaseOrder.class);
        util.exportExcel(response, list, "采购单数据");
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:query')")
    @GetMapping(value = "/{purchaseId}")
    public AjaxResult getInfo(@PathVariable Long purchaseId)
    {
        return success(purchaseOrderService.selectScmPurchaseOrderById(purchaseId));
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:add')")
    @Log(title = "采购单管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ScmPurchaseOrder purchaseOrder)
    {
        purchaseOrder.setCreateBy(getUsername());
        return toAjax(purchaseOrderService.insertScmPurchaseOrder(purchaseOrder));
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:edit')")
    @Log(title = "采购单管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ScmPurchaseOrder purchaseOrder)
    {
        purchaseOrder.setUpdateBy(getUsername());
        return toAjax(purchaseOrderService.updateScmPurchaseOrder(purchaseOrder));
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:remove')")
    @Log(title = "采购单管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{purchaseIds}")
    public AjaxResult remove(@PathVariable Long[] purchaseIds)
    {
        return toAjax(purchaseOrderService.deleteScmPurchaseOrderByIds(purchaseIds));
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:submit')")
    @Log(title = "采购单提交", businessType = BusinessType.UPDATE)
    @PutMapping("/submit/{purchaseId}")
    public AjaxResult submit(@PathVariable Long purchaseId)
    {
        return toAjax(purchaseOrderService.submitPurchaseOrder(purchaseId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:approve')")
    @Log(title = "采购单审批通过", businessType = BusinessType.UPDATE)
    @PutMapping("/approve/{purchaseId}")
    public AjaxResult approve(@PathVariable Long purchaseId)
    {
        return toAjax(purchaseOrderService.approvePurchaseOrder(purchaseId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:approve')")
    @Log(title = "采购单驳回", businessType = BusinessType.UPDATE)
    @PutMapping("/reject/{purchaseId}")
    public AjaxResult reject(@PathVariable Long purchaseId)
    {
        return toAjax(purchaseOrderService.rejectPurchaseOrder(purchaseId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:receive')")
    @Log(title = "采购到货登记", businessType = BusinessType.UPDATE)
    @PutMapping("/receive")
    public AjaxResult receive(@RequestBody ScmPurchaseOrder purchaseOrder)
    {
        return toAjax(purchaseOrderService.receivePurchaseOrder(purchaseOrder, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('scm:purchase:inspect')")
    @Log(title = "采购质检入库", businessType = BusinessType.UPDATE)
    @PutMapping("/inspect")
    public AjaxResult inspect(@RequestBody ScmPurchaseOrder purchaseOrder)
    {
        return toAjax(purchaseOrderService.inspectPurchaseOrder(purchaseOrder, getUsername()));
    }
}
