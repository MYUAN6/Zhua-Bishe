package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.ScmWarehouse;

/**
 * 仓库Mapper接口
 */
public interface ScmWarehouseMapper
{
    public List<ScmWarehouse> selectScmWarehouseList(ScmWarehouse warehouse);

    public List<ScmWarehouse> selectScmWarehouseAll();

    public ScmWarehouse selectScmWarehouseById(Long warehouseId);

    public ScmWarehouse selectScmWarehouseByCode(String warehouseCode);

    public int insertScmWarehouse(ScmWarehouse warehouse);

    public int updateScmWarehouse(ScmWarehouse warehouse);

    public int deleteScmWarehouseByIds(Long[] warehouseIds);
}
