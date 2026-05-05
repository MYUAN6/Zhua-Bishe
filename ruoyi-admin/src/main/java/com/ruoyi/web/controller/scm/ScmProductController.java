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
import com.ruoyi.system.domain.ScmProduct;
import com.ruoyi.system.service.IScmProductService;

/**
 * 商品SKU管理
 */
@RestController
@RequestMapping("/scm/product")
public class ScmProductController extends BaseController
{
    @Autowired
    private IScmProductService productService;

    @PreAuthorize("@ss.hasPermi('scm:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(ScmProduct product)
    {
        startPage();
        List<ScmProduct> list = productService.selectScmProductList(product);
        return getDataTable(list);
    }

    @GetMapping("/options")
    public AjaxResult options()
    {
        return success(productService.selectScmProductAll());
    }

    @PreAuthorize("@ss.hasPermi('scm:product:export')")
    @Log(title = "商品SKU管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ScmProduct product)
    {
        List<ScmProduct> list = productService.selectScmProductList(product);
        ExcelUtil<ScmProduct> util = new ExcelUtil<ScmProduct>(ScmProduct.class);
        util.exportExcel(response, list, "商品SKU数据");
    }

    @PreAuthorize("@ss.hasPermi('scm:product:query')")
    @GetMapping(value = "/{productId}")
    public AjaxResult getInfo(@PathVariable Long productId)
    {
        return success(productService.selectScmProductById(productId));
    }

    @PreAuthorize("@ss.hasPermi('scm:product:add')")
    @Log(title = "商品SKU管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody ScmProduct product)
    {
        product.setCreateBy(getUsername());
        return toAjax(productService.insertScmProduct(product));
    }

    @PreAuthorize("@ss.hasPermi('scm:product:edit')")
    @Log(title = "商品SKU管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody ScmProduct product)
    {
        product.setUpdateBy(getUsername());
        return toAjax(productService.updateScmProduct(product));
    }

    @PreAuthorize("@ss.hasPermi('scm:product:remove')")
    @Log(title = "商品SKU管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{productIds}")
    public AjaxResult remove(@PathVariable Long[] productIds)
    {
        return toAjax(productService.deleteScmProductByIds(productIds));
    }
}
