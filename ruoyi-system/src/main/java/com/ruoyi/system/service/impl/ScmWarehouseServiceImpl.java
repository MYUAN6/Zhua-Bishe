package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.ScmWarehouse;
import com.ruoyi.system.mapper.ScmWarehouseMapper;
import com.ruoyi.system.service.IScmWarehouseService;

/**
 * 仓库Service业务层处理
 */
@Service
public class ScmWarehouseServiceImpl implements IScmWarehouseService
{
    @Autowired
    private ScmWarehouseMapper warehouseMapper;

    @Override
    public List<ScmWarehouse> selectScmWarehouseList(ScmWarehouse warehouse)
    {
        return warehouseMapper.selectScmWarehouseList(warehouse);
    }

    @Override
    public List<ScmWarehouse> selectScmWarehouseAll()
    {
        return warehouseMapper.selectScmWarehouseAll();
    }

    @Override
    public ScmWarehouse selectScmWarehouseById(Long warehouseId)
    {
        return warehouseMapper.selectScmWarehouseById(warehouseId);
    }

    @Override
    public int insertScmWarehouse(ScmWarehouse warehouse)
    {
        checkWarehouseCodeUnique(warehouse);
        return warehouseMapper.insertScmWarehouse(warehouse);
    }

    @Override
    public int updateScmWarehouse(ScmWarehouse warehouse)
    {
        checkWarehouseCodeUnique(warehouse);
        return warehouseMapper.updateScmWarehouse(warehouse);
    }

    @Override
    public int deleteScmWarehouseByIds(Long[] warehouseIds)
    {
        return warehouseMapper.deleteScmWarehouseByIds(warehouseIds);
    }

    private void checkWarehouseCodeUnique(ScmWarehouse warehouse)
    {
        if (StringUtils.isEmpty(warehouse.getWarehouseCode()))
        {
            return;
        }
        ScmWarehouse exists = warehouseMapper.selectScmWarehouseByCode(warehouse.getWarehouseCode());
        Long warehouseId = warehouse.getWarehouseId() == null ? -1L : warehouse.getWarehouseId();
        if (exists != null && !exists.getWarehouseId().equals(warehouseId))
        {
            throw new ServiceException("仓库编码已存在");
        }
    }
}
