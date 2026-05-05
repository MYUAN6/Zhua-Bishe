package com.ruoyi.system.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 库存对象 scm_inventory
 */
public class ScmInventory extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 库存ID */
    private Long inventoryId;

    /** 商品ID */
    private Long productId;

    /** 仓库ID */
    private Long warehouseId;

    /** 库位编码 */
    @Excel(name = "库位编码")
    private String locationCode;

    /** 在库数量 */
    @Excel(name = "在库数量")
    private Integer quantity;

    /** 锁定数量 */
    @Excel(name = "锁定数量")
    private Integer lockedQuantity;

    /** 可用数量 */
    @Excel(name = "可用数量")
    private Integer availableQuantity;

    /** 安全库存 */
    @Excel(name = "安全库存")
    private Integer safetyStock;

    /** 状态（0正常 1冻结） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=冻结")
    private String status;

    /** SKU编码 */
    @Excel(name = "SKU编码")
    private String skuCode;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 仓库名称 */
    @Excel(name = "仓库名称")
    private String warehouseName;

    /** 只看低库存 */
    private Boolean onlyLowStock;

    public Long getInventoryId()
    {
        return inventoryId;
    }

    public void setInventoryId(Long inventoryId)
    {
        this.inventoryId = inventoryId;
    }

    public Long getProductId()
    {
        return productId;
    }

    public void setProductId(Long productId)
    {
        this.productId = productId;
    }

    public Long getWarehouseId()
    {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId)
    {
        this.warehouseId = warehouseId;
    }

    public String getLocationCode()
    {
        return locationCode;
    }

    public void setLocationCode(String locationCode)
    {
        this.locationCode = locationCode;
    }

    public Integer getQuantity()
    {
        return quantity;
    }

    public void setQuantity(Integer quantity)
    {
        this.quantity = quantity;
    }

    public Integer getLockedQuantity()
    {
        return lockedQuantity;
    }

    public void setLockedQuantity(Integer lockedQuantity)
    {
        this.lockedQuantity = lockedQuantity;
    }

    public Integer getAvailableQuantity()
    {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity)
    {
        this.availableQuantity = availableQuantity;
    }

    public Integer getSafetyStock()
    {
        return safetyStock;
    }

    public void setSafetyStock(Integer safetyStock)
    {
        this.safetyStock = safetyStock;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getSkuCode()
    {
        return skuCode;
    }

    public void setSkuCode(String skuCode)
    {
        this.skuCode = skuCode;
    }

    public String getProductName()
    {
        return productName;
    }

    public void setProductName(String productName)
    {
        this.productName = productName;
    }

    public String getWarehouseName()
    {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName)
    {
        this.warehouseName = warehouseName;
    }

    public Boolean getOnlyLowStock()
    {
        return onlyLowStock;
    }

    public void setOnlyLowStock(Boolean onlyLowStock)
    {
        this.onlyLowStock = onlyLowStock;
    }
}
