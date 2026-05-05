package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.ScmPurchaseOrder;

public interface IScmPurchaseOrderService
{
    public List<ScmPurchaseOrder> selectScmPurchaseOrderList(ScmPurchaseOrder purchaseOrder);

    public ScmPurchaseOrder selectScmPurchaseOrderById(Long purchaseId);

    public int insertScmPurchaseOrder(ScmPurchaseOrder purchaseOrder);

    public int updateScmPurchaseOrder(ScmPurchaseOrder purchaseOrder);

    public int deleteScmPurchaseOrderByIds(Long[] purchaseIds);

    public int submitPurchaseOrder(Long purchaseId, String username);

    public int approvePurchaseOrder(Long purchaseId, String username);

    public int rejectPurchaseOrder(Long purchaseId, String username);

    public int receivePurchaseOrder(ScmPurchaseOrder purchaseOrder, String username);

    public int inspectPurchaseOrder(ScmPurchaseOrder purchaseOrder, String username);
}
