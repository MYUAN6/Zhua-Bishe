package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.ScmWarehouse;

public interface IScmWarehouseService
{
    public List<ScmWarehouse> selectScmWarehouseList(ScmWarehouse warehouse);

    public List<ScmWarehouse> selectScmWarehouseAll();

    public ScmWarehouse selectScmWarehouseById(Long warehouseId);

    public int insertScmWarehouse(ScmWarehouse warehouse);

    public int updateScmWarehouse(ScmWarehouse warehouse);

    public int deleteScmWarehouseByIds(Long[] warehouseIds);
}
