package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.ScmSupplier;

/**
 * 供应商Mapper接口
 */
public interface ScmSupplierMapper
{
    public List<ScmSupplier> selectScmSupplierList(ScmSupplier supplier);

    public List<ScmSupplier> selectScmSupplierAll();

    public ScmSupplier selectScmSupplierById(Long supplierId);

    public ScmSupplier selectScmSupplierByCode(String supplierCode);

    public int insertScmSupplier(ScmSupplier supplier);

    public int updateScmSupplier(ScmSupplier supplier);

    public int updateCooperation(Long supplierId);

    public int deleteScmSupplierByIds(Long[] supplierIds);
}
