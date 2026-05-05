package com.ruoyi.system.service.impl;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.ScmDashboardMapper;
import com.ruoyi.system.service.IScmDashboardService;

/**
 * 供应链驾驶舱Service业务层处理
 */
@Service
public class ScmDashboardServiceImpl implements IScmDashboardService
{
    @Autowired
    private ScmDashboardMapper dashboardMapper;

    @Override
    public Map<String, Object> getDashboard()
    {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("supplierCount", dashboardMapper.selectSupplierCount());
        data.put("purchasePendingCount", dashboardMapper.selectPurchasePendingCount());
        data.put("salesPendingCount", dashboardMapper.selectSalesPendingCount());
        data.put("lowStockCount", dashboardMapper.selectLowStockCount());
        data.put("inventoryAvailableTotal", dashboardMapper.selectInventoryAvailableTotal());
        data.put("salesAmountTotal", dashboardMapper.selectSalesAmountTotal());
        data.put("inventoryByWarehouse", dashboardMapper.selectInventoryByWarehouse());
        data.put("orderStatusCount", dashboardMapper.selectOrderStatusCount());
        data.put("recentFulfillment", dashboardMapper.selectRecentFulfillment());
        return data;
    }
}
