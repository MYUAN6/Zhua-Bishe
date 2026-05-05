package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.ScmProduct;
import com.ruoyi.system.domain.ScmSalesOrder;
import com.ruoyi.system.mapper.ScmInventoryMapper;
import com.ruoyi.system.mapper.ScmProductMapper;
import com.ruoyi.system.mapper.ScmSalesOrderMapper;
import com.ruoyi.system.service.IScmSalesOrderService;

/**
 * 销售订单Service业务层处理
 */
@Service
public class ScmSalesOrderServiceImpl implements IScmSalesOrderService
{
    @Autowired
    private ScmSalesOrderMapper salesOrderMapper;

    @Autowired
    private ScmProductMapper productMapper;

    @Autowired
    private ScmInventoryMapper inventoryMapper;

    @Override
    public List<ScmSalesOrder> selectScmSalesOrderList(ScmSalesOrder salesOrder)
    {
        return salesOrderMapper.selectScmSalesOrderList(salesOrder);
    }

    @Override
    public ScmSalesOrder selectScmSalesOrderById(Long salesId)
    {
        return salesOrderMapper.selectScmSalesOrderById(salesId);
    }

    @Override
    public int insertScmSalesOrder(ScmSalesOrder salesOrder)
    {
        if (StringUtils.isEmpty(salesOrder.getSalesNo()))
        {
            salesOrder.setSalesNo(buildOrderNo("SO"));
        }
        if (salesOrder.getOrderTime() == null)
        {
            salesOrder.setOrderTime(new Date());
        }
        if (StringUtils.isEmpty(salesOrder.getOrderStatus()))
        {
            salesOrder.setOrderStatus("0");
        }
        fillSalesPrice(salesOrder);
        return salesOrderMapper.insertScmSalesOrder(salesOrder);
    }

    @Override
    public int updateScmSalesOrder(ScmSalesOrder salesOrder)
    {
        fillSalesPrice(salesOrder);
        return salesOrderMapper.updateScmSalesOrder(salesOrder);
    }

    @Override
    public int deleteScmSalesOrderByIds(Long[] salesIds)
    {
        return salesOrderMapper.deleteScmSalesOrderByIds(salesIds);
    }

    @Override
    public int approveSalesOrder(Long salesId, String username)
    {
        ScmSalesOrder order = requireSales(salesId);
        if (!"0".equals(order.getOrderStatus()))
        {
            throw new ServiceException("只有待审核订单可以审核通过");
        }
        ScmSalesOrder update = new ScmSalesOrder();
        update.setSalesId(salesId);
        update.setOrderStatus("1");
        update.setAuditBy(username);
        update.setAuditTime(new Date());
        update.setUpdateBy(username);
        return salesOrderMapper.updateScmSalesOrder(update);
    }

    @Override
    public int rejectSalesOrder(Long salesId, String username)
    {
        ScmSalesOrder order = requireSales(salesId);
        if (!"0".equals(order.getOrderStatus()))
        {
            throw new ServiceException("只有待审核订单可以驳回");
        }
        ScmSalesOrder update = new ScmSalesOrder();
        update.setSalesId(salesId);
        update.setOrderStatus("2");
        update.setAuditBy(username);
        update.setAuditTime(new Date());
        update.setUpdateBy(username);
        return salesOrderMapper.updateScmSalesOrder(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int lockSalesOrder(Long salesId, String username)
    {
        ScmSalesOrder order = requireSales(salesId);
        if (!"1".equals(order.getOrderStatus()))
        {
            throw new ServiceException("只有审核通过的订单可以锁定库存");
        }
        int rows = inventoryMapper.lockStock(order.getProductId(), order.getWarehouseId(), order.getOrderQuantity(), username);
        if (rows == 0)
        {
            throw new ServiceException("库存不足或库存已冻结，无法锁定");
        }
        ScmSalesOrder update = new ScmSalesOrder();
        update.setSalesId(salesId);
        update.setLockedQuantity(order.getOrderQuantity());
        update.setOrderStatus("3");
        update.setUpdateBy(username);
        return salesOrderMapper.updateScmSalesOrder(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int shipSalesOrder(ScmSalesOrder salesOrder, String username)
    {
        ScmSalesOrder order = requireSales(salesOrder.getSalesId());
        if (!"3".equals(order.getOrderStatus()))
        {
            throw new ServiceException("只有已锁库订单可以发货");
        }
        Integer shippedQuantity = salesOrder.getShippedQuantity() == null ? order.getLockedQuantity() : salesOrder.getShippedQuantity();
        if (shippedQuantity == null || shippedQuantity <= 0 || shippedQuantity > order.getLockedQuantity())
        {
            throw new ServiceException("发货数量必须大于0且不能超过锁定数量");
        }
        int rows = inventoryMapper.shipLockedStock(order.getProductId(), order.getWarehouseId(), shippedQuantity, username);
        if (rows == 0)
        {
            throw new ServiceException("库存锁定数量不足，无法发货");
        }
        ScmSalesOrder update = new ScmSalesOrder();
        update.setSalesId(order.getSalesId());
        update.setShippedQuantity(shippedQuantity);
        update.setLogisticsCompany(salesOrder.getLogisticsCompany());
        update.setLogisticsNo(salesOrder.getLogisticsNo());
        update.setOrderStatus("4");
        update.setShipTime(new Date());
        update.setUpdateBy(username);
        return salesOrderMapper.updateScmSalesOrder(update);
    }

    private ScmSalesOrder requireSales(Long salesId)
    {
        ScmSalesOrder order = salesOrderMapper.selectScmSalesOrderById(salesId);
        if (order == null)
        {
            throw new ServiceException("销售订单不存在");
        }
        return order;
    }

    private void fillSalesPrice(ScmSalesOrder order)
    {
        if (order.getSalePrice() == null && order.getProductId() != null)
        {
            ScmProduct product = productMapper.selectScmProductById(order.getProductId());
            if (product != null)
            {
                order.setSalePrice(product.getSalePrice());
            }
        }
        if (order.getSalePrice() != null && order.getOrderQuantity() != null)
        {
            order.setTotalAmount(order.getSalePrice().multiply(BigDecimal.valueOf(order.getOrderQuantity())));
        }
    }

    private String buildOrderNo(String prefix)
    {
        return prefix + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + ThreadLocalRandom.current().nextInt(100, 999);
    }
}
