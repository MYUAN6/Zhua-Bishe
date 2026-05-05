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
import com.ruoyi.system.domain.ScmPurchaseOrder;
import com.ruoyi.system.mapper.ScmInventoryMapper;
import com.ruoyi.system.mapper.ScmProductMapper;
import com.ruoyi.system.mapper.ScmPurchaseOrderMapper;
import com.ruoyi.system.mapper.ScmSupplierMapper;
import com.ruoyi.system.service.IScmPurchaseOrderService;

/**
 * 采购单Service业务层处理
 */
@Service
public class ScmPurchaseOrderServiceImpl implements IScmPurchaseOrderService
{
    @Autowired
    private ScmPurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private ScmProductMapper productMapper;

    @Autowired
    private ScmInventoryMapper inventoryMapper;

    @Autowired
    private ScmSupplierMapper supplierMapper;

    @Override
    public List<ScmPurchaseOrder> selectScmPurchaseOrderList(ScmPurchaseOrder purchaseOrder)
    {
        return purchaseOrderMapper.selectScmPurchaseOrderList(purchaseOrder);
    }

    @Override
    public ScmPurchaseOrder selectScmPurchaseOrderById(Long purchaseId)
    {
        return purchaseOrderMapper.selectScmPurchaseOrderById(purchaseId);
    }

    @Override
    public int insertScmPurchaseOrder(ScmPurchaseOrder purchaseOrder)
    {
        if (StringUtils.isEmpty(purchaseOrder.getPurchaseNo()))
        {
            purchaseOrder.setPurchaseNo(buildOrderNo("PO"));
        }
        if (StringUtils.isEmpty(purchaseOrder.getOrderStatus()))
        {
            purchaseOrder.setOrderStatus("0");
        }
        fillPurchasePrice(purchaseOrder);
        return purchaseOrderMapper.insertScmPurchaseOrder(purchaseOrder);
    }

    @Override
    public int updateScmPurchaseOrder(ScmPurchaseOrder purchaseOrder)
    {
        fillPurchasePrice(purchaseOrder);
        return purchaseOrderMapper.updateScmPurchaseOrder(purchaseOrder);
    }

    @Override
    public int deleteScmPurchaseOrderByIds(Long[] purchaseIds)
    {
        return purchaseOrderMapper.deleteScmPurchaseOrderByIds(purchaseIds);
    }

    @Override
    public int submitPurchaseOrder(Long purchaseId, String username)
    {
        ScmPurchaseOrder order = requirePurchase(purchaseId);
        if (!"0".equals(order.getOrderStatus()) && !"3".equals(order.getOrderStatus()))
        {
            throw new ServiceException("只有草稿或已驳回的采购单可以提交");
        }
        ScmPurchaseOrder update = new ScmPurchaseOrder();
        update.setPurchaseId(purchaseId);
        update.setOrderStatus("1");
        update.setSubmitTime(new Date());
        update.setUpdateBy(username);
        return purchaseOrderMapper.updateScmPurchaseOrder(update);
    }

    @Override
    public int approvePurchaseOrder(Long purchaseId, String username)
    {
        ScmPurchaseOrder order = requirePurchase(purchaseId);
        if (!"1".equals(order.getOrderStatus()))
        {
            throw new ServiceException("只有待审批采购单可以审核通过");
        }
        ScmPurchaseOrder update = new ScmPurchaseOrder();
        update.setPurchaseId(purchaseId);
        update.setOrderStatus("2");
        update.setAuditBy(username);
        update.setAuditTime(new Date());
        update.setUpdateBy(username);
        return purchaseOrderMapper.updateScmPurchaseOrder(update);
    }

    @Override
    public int rejectPurchaseOrder(Long purchaseId, String username)
    {
        ScmPurchaseOrder order = requirePurchase(purchaseId);
        if (!"1".equals(order.getOrderStatus()))
        {
            throw new ServiceException("只有待审批采购单可以驳回");
        }
        ScmPurchaseOrder update = new ScmPurchaseOrder();
        update.setPurchaseId(purchaseId);
        update.setOrderStatus("3");
        update.setAuditBy(username);
        update.setAuditTime(new Date());
        update.setUpdateBy(username);
        return purchaseOrderMapper.updateScmPurchaseOrder(update);
    }

    @Override
    public int receivePurchaseOrder(ScmPurchaseOrder purchaseOrder, String username)
    {
        ScmPurchaseOrder order = requirePurchase(purchaseOrder.getPurchaseId());
        if (!"2".equals(order.getOrderStatus()) && !"4".equals(order.getOrderStatus()))
        {
            throw new ServiceException("只有已通过或运输中的采购单可以登记到货");
        }
        if (purchaseOrder.getReceivedQuantity() == null || purchaseOrder.getReceivedQuantity() < 0)
        {
            throw new ServiceException("实收数量不能小于0");
        }
        ScmPurchaseOrder update = new ScmPurchaseOrder();
        update.setPurchaseId(order.getPurchaseId());
        update.setReceivedQuantity(purchaseOrder.getReceivedQuantity());
        update.setLogisticsCompany(purchaseOrder.getLogisticsCompany());
        update.setLogisticsNo(purchaseOrder.getLogisticsNo());
        update.setOrderStatus("5");
        update.setUpdateBy(username);
        return purchaseOrderMapper.updateScmPurchaseOrder(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int inspectPurchaseOrder(ScmPurchaseOrder purchaseOrder, String username)
    {
        ScmPurchaseOrder order = requirePurchase(purchaseOrder.getPurchaseId());
        if (!"5".equals(order.getOrderStatus()))
        {
            throw new ServiceException("只有已到货采购单可以质检入库");
        }
        Integer qualifiedQuantity = purchaseOrder.getQualifiedQuantity();
        if (qualifiedQuantity == null || qualifiedQuantity <= 0)
        {
            throw new ServiceException("合格数量必须大于0");
        }
        if (order.getReceivedQuantity() != null && qualifiedQuantity > order.getReceivedQuantity())
        {
            throw new ServiceException("合格数量不能大于实收数量");
        }
        String locationCode = StringUtils.isEmpty(purchaseOrder.getLocationCode()) ? "A-00-01" : purchaseOrder.getLocationCode();
        inventoryMapper.addOnHand(order.getProductId(), order.getWarehouseId(), locationCode, qualifiedQuantity, username);
        supplierMapper.updateCooperation(order.getSupplierId());

        ScmPurchaseOrder update = new ScmPurchaseOrder();
        update.setPurchaseId(order.getPurchaseId());
        update.setQualifiedQuantity(qualifiedQuantity);
        update.setQualityResult(purchaseOrder.getQualityResult());
        update.setLocationCode(locationCode);
        update.setOrderStatus("6");
        update.setUpdateBy(username);
        return purchaseOrderMapper.updateScmPurchaseOrder(update);
    }

    private ScmPurchaseOrder requirePurchase(Long purchaseId)
    {
        ScmPurchaseOrder order = purchaseOrderMapper.selectScmPurchaseOrderById(purchaseId);
        if (order == null)
        {
            throw new ServiceException("采购单不存在");
        }
        return order;
    }

    private void fillPurchasePrice(ScmPurchaseOrder order)
    {
        if (order.getUnitPrice() == null && order.getProductId() != null)
        {
            ScmProduct product = productMapper.selectScmProductById(order.getProductId());
            if (product != null)
            {
                order.setUnitPrice(product.getPurchasePrice());
            }
        }
        if (order.getUnitPrice() != null && order.getPurchaseQuantity() != null)
        {
            order.setTotalAmount(order.getUnitPrice().multiply(BigDecimal.valueOf(order.getPurchaseQuantity())));
        }
    }

    private String buildOrderNo(String prefix)
    {
        return prefix + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + ThreadLocalRandom.current().nextInt(100, 999);
    }
}
