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
import com.ruoyi.system.domain.ScmInventory;
import com.ruoyi.system.service.IScmInventoryService;

/**
 * 库存管理
 */
@RestController
@RequestMapping("/scm/inventory")
public class ScmInventoryController extends BaseController
{
    @Autowired
    private IScmInventoryService inventoryService;

    @PreAuthorize("@ss.hasPermi('scm:inventory:list')")
    @GetMapping("/list")
    public TableDataInfo list(ScmInventory inventory)
    {
        startPage();
        List<ScmInventory> list = inventoryService.selectScmInventoryList(inventory);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('scm:inventory:export')")
    @Log(title = "库存管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ScmInventory inventory)
    {
        List<ScmInventory> list = inventoryService.selectScmInventoryList(inventory);
        ExcelUtil<ScmInventory> util = new ExcelUtil<ScmInventory>(ScmInventory.class);
        util.exportExcel(response, list, "库存数据");
    }

    @PreAuthorize("@ss.hasPermi('scm:inventory:query')")
    @GetMapping(value = "/{inventoryId}")
    public AjaxResult getInfo(@PathVariable Long inventoryId)
    {
        return success(inventoryService.selectScmInventoryById(inventoryId));
    }

    @PreAuthorize("@ss.hasPermi('scm:inventory:add')")
    @Log(title = "库存管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ScmInventory inventory)
    {
        inventory.setCreateBy(getUsername());
        return toAjax(inventoryService.insertScmInventory(inventory));
    }

    @PreAuthorize("@ss.hasPermi('scm:inventory:edit')")
    @Log(title = "库存管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ScmInventory inventory)
    {
        inventory.setUpdateBy(getUsername());
        return toAjax(inventoryService.updateScmInventory(inventory));
    }

    @PreAuthorize("@ss.hasPermi('scm:inventory:remove')")
    @Log(title = "库存管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{inventoryIds}")
    public AjaxResult remove(@PathVariable Long[] inventoryIds)
    {
        return toAjax(inventoryService.deleteScmInventoryByIds(inventoryIds));
    }
}
