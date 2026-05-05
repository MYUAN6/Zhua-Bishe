package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.ScmSupplier;

public interface IScmSupplierService
{
    public List<ScmSupplier> selectScmSupplierList(ScmSupplier supplier);

    public List<ScmSupplier> selectScmSupplierAll();

    public ScmSupplier selectScmSupplierById(Long supplierId);

    public int insertScmSupplier(ScmSupplier supplier);

    public int updateScmSupplier(ScmSupplier supplier);

    public int deleteScmSupplierByIds(Long[] supplierIds);
}
