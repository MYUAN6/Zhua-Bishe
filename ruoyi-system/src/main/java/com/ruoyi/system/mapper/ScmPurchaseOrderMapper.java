package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.ScmPurchaseOrder;

/**
 * 采购单Mapper接口
 */
public interface ScmPurchaseOrderMapper
{
    public List<ScmPurchaseOrder> selectScmPurchaseOrderList(ScmPurchaseOrder purchaseOrder);

    public ScmPurchaseOrder selectScmPurchaseOrderById(Long purchaseId);

    public int insertScmPurchaseOrder(ScmPurchaseOrder purchaseOrder);

    public int updateScmPurchaseOrder(ScmPurchaseOrder purchaseOrder);

    public int deleteScmPurchaseOrderByIds(Long[] purchaseIds);
}
