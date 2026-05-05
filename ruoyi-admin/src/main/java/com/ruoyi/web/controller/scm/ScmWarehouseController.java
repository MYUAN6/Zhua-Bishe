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
import com.ruoyi.system.domain.ScmWarehouse;
import com.ruoyi.system.service.IScmWarehouseService;

/**
 * 仓库管理
 */
@RestController
@RequestMapping("/scm/warehouse")
public class ScmWarehouseController extends BaseController
{
    @Autowired
    private IScmWarehouseService warehouseService;

    @PreAuthorize("@ss.hasPermi('scm:warehouse:list')")
    @GetMapping("/list")
    public TableDataInfo list(ScmWarehouse warehouse)
    {
        startPage();
        List<ScmWarehouse> list = warehouseService.selectScmWarehouseList(warehouse);
        return getDataTable(list);
    }

    @GetMapping("/options")
    public AjaxResult options()
    {
        return success(warehouseService.selectScmWarehouseAll());
    }

    @PreAuthorize("@ss.hasPermi('scm:warehouse:export')")
    @Log(title = "仓库管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ScmWarehouse warehouse)
    {
        List<ScmWarehouse> list = warehouseService.selectScmWarehouseList(warehouse);
        ExcelUtil<ScmWarehouse> util = new ExcelUtil<ScmWarehouse>(ScmWarehouse.class);
        util.exportExcel(response, list, "仓库数据");
    }

    @PreAuthorize("@ss.hasPermi('scm:warehouse:query')")
    @GetMapping(value = "/{warehouseId}")
    public AjaxResult getInfo(@PathVariable Long warehouseId)
    {
        return success(warehouseService.selectScmWarehouseById(warehouseId));
    }

    @PreAuthorize("@ss.hasPermi('scm:warehouse:add')")
    @Log(title = "仓库管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ScmWarehouse warehouse)
    {
        warehouse.setCreateBy(getUsername());
        return toAjax(warehouseService.insertScmWarehouse(warehouse));
    }

    @PreAuthorize("@ss.hasPermi('scm:warehouse:edit')")
    @Log(title = "仓库管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ScmWarehouse warehouse)
    {
        warehouse.setUpdateBy(getUsername());
        return toAjax(warehouseService.updateScmWarehouse(warehouse));
    }

    @PreAuthorize("@ss.hasPermi('scm:warehouse:remove')")
    @Log(title = "仓库管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{warehouseIds}")
    public AjaxResult remove(@PathVariable Long[] warehouseIds)
    {
        return toAjax(warehouseService.deleteScmWarehouseByIds(warehouseIds));
    }
}
