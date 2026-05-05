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
import com.ruoyi.system.domain.ScmSupplier;
import com.ruoyi.system.service.IScmSupplierService;

/**
 * 供应商管理
 */
@RestController
@RequestMapping("/scm/supplier")
public class ScmSupplierController extends BaseController
{
    @Autowired
    private IScmSupplierService supplierService;

    @PreAuthorize("@ss.hasPermi('scm:supplier:list')")
    @GetMapping("/list")
    public TableDataInfo list(ScmSupplier supplier)
    {
        startPage();
        List<ScmSupplier> list = supplierService.selectScmSupplierList(supplier);
        return getDataTable(list);
    }

    @GetMapping("/options")
    public AjaxResult options()
    {
        return success(supplierService.selectScmSupplierAll());
    }

    @PreAuthorize("@ss.hasPermi('scm:supplier:export')")
    @Log(title = "供应商管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ScmSupplier supplier)
    {
        List<ScmSupplier> list = supplierService.selectScmSupplierList(supplier);
        ExcelUtil<ScmSupplier> util = new ExcelUtil<ScmSupplier>(ScmSupplier.class);
        util.exportExcel(response, list, "供应商数据");
    }

    @PreAuthorize("@ss.hasPermi('scm:supplier:query')")
    @GetMapping(value = "/{supplierId}")
    public AjaxResult getInfo(@PathVariable Long supplierId)
    {
        return success(supplierService.selectScmSupplierById(supplierId));
    }

    @PreAuthorize("@ss.hasPermi('scm:supplier:add')")
    @Log(title = "供应商管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ScmSupplier supplier)
    {
        supplier.setCreateBy(getUsername());
        return toAjax(supplierService.insertScmSupplier(supplier));
    }

    @PreAuthorize("@ss.hasPermi('scm:supplier:edit')")
    @Log(title = "供应商管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ScmSupplier supplier)
    {
        supplier.setUpdateBy(getUsername());
        return toAjax(supplierService.updateScmSupplier(supplier));
    }

    @PreAuthorize("@ss.hasPermi('scm:supplier:remove')")
    @Log(title = "供应商管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{supplierIds}")
    public AjaxResult remove(@PathVariable Long[] supplierIds)
    {
        return toAjax(supplierService.deleteScmSupplierByIds(supplierIds));
    }
}
