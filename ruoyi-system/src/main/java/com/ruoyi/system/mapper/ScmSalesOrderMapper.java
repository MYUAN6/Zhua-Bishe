package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.ScmSalesOrder;

/**
 * 销售订单Mapper接口
 */
public interface ScmSalesOrderMapper
{
    public List<ScmSalesOrder> selectScmSalesOrderList(ScmSalesOrder salesOrder);

    public ScmSalesOrder selectScmSalesOrderById(Long salesId);

    public int insertScmSalesOrder(ScmSalesOrder salesOrder);

    public int updateScmSalesOrder(ScmSalesOrder salesOrder);

    public int deleteScmSalesOrderByIds(Long[] salesIds);
}
