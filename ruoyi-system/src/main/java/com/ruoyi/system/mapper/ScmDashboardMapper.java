package com.ruoyi.system.mapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 供应链驾驶舱Mapper接口
 */
public interface ScmDashboardMapper
{
    public Integer selectSupplierCount();

    public Integer selectPurchasePendingCount();

    public Integer selectSalesPendingCount();

    public Integer selectLowStockCount();

    public BigDecimal selectInventoryAvailableTotal();

    public BigDecimal selectSalesAmountTotal();

    public List<Map<String, Object>> selectInventoryByWarehouse();

    public List<Map<String, Object>> selectOrderStatusCount();

    public List<Map<String, Object>> selectRecentFulfillment();
}
