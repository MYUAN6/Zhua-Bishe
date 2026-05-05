package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.ScmInventory;

public interface IScmInventoryService
{
    public List<ScmInventory> selectScmInventoryList(ScmInventory inventory);

    public ScmInventory selectScmInventoryById(Long inventoryId);

    public int insertScmInventory(ScmInventory inventory);

    public int updateScmInventory(ScmInventory inventory);

    public int deleteScmInventoryByIds(Long[] inventoryIds);
}
