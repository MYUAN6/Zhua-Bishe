package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.ScmInventory;

/**
 * 库存Mapper接口
 */
public interface ScmInventoryMapper
{
    public List<ScmInventory> selectScmInventoryList(ScmInventory inventory);

    public ScmInventory selectScmInventoryById(Long inventoryId);

    public ScmInventory selectScmInventoryByProductWarehouse(@Param("productId") Long productId, @Param("warehouseId") Long warehouseId);

    public int insertScmInventory(ScmInventory inventory);

    public int updateScmInventory(ScmInventory inventory);

    public int deleteScmInventoryByIds(Long[] inventoryIds);

    public int addOnHand(@Param("productId") Long productId, @Param("warehouseId") Long warehouseId,
                         @Param("locationCode") String locationCode, @Param("quantity") Integer quantity,
                         @Param("operator") String operator);

    public int lockStock(@Param("productId") Long productId, @Param("warehouseId") Long warehouseId,
                         @Param("quantity") Integer quantity, @Param("operator") String operator);

    public int shipLockedStock(@Param("productId") Long productId, @Param("warehouseId") Long warehouseId,
                               @Param("quantity") Integer quantity, @Param("operator") String operator);

    public int countLowStock();
}
