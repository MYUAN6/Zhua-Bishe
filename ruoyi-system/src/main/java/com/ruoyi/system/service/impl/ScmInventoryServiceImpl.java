package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.ScmInventory;
import com.ruoyi.system.mapper.ScmInventoryMapper;
import com.ruoyi.system.service.IScmInventoryService;

/**
 * 库存Service业务层处理
 */
@Service
public class ScmInventoryServiceImpl implements IScmInventoryService
{
    @Autowired
    private ScmInventoryMapper inventoryMapper;

    @Override
    public List<ScmInventory> selectScmInventoryList(ScmInventory inventory)
    {
        return inventoryMapper.selectScmInventoryList(inventory);
    }

    @Override
    public ScmInventory selectScmInventoryById(Long inventoryId)
    {
        return inventoryMapper.selectScmInventoryById(inventoryId);
    }

    @Override
    public int insertScmInventory(ScmInventory inventory)
    {
        return inventoryMapper.insertScmInventory(inventory);
    }

    @Override
    public int updateScmInventory(ScmInventory inventory)
    {
        return inventoryMapper.updateScmInventory(inventory);
    }

    @Override
    public int deleteScmInventoryByIds(Long[] inventoryIds)
    {
        return inventoryMapper.deleteScmInventoryByIds(inventoryIds);
    }
}
