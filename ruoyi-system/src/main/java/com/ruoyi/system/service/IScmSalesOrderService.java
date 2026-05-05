package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.ScmSalesOrder;

public interface IScmSalesOrderService
{
    public List<ScmSalesOrder> selectScmSalesOrderList(ScmSalesOrder salesOrder);

    public ScmSalesOrder selectScmSalesOrderById(Long salesId);

    public int insertScmSalesOrder(ScmSalesOrder salesOrder);

    public int updateScmSalesOrder(ScmSalesOrder salesOrder);

    public int deleteScmSalesOrderByIds(Long[] salesIds);

    public int approveSalesOrder(Long salesId, String username);

    public int rejectSalesOrder(Long salesId, String username);

    public int lockSalesOrder(Long salesId, String username);

    public int shipSalesOrder(ScmSalesOrder salesOrder, String username);
}
