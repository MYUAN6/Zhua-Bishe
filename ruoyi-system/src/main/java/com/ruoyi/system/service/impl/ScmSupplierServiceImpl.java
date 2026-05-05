package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.ScmSupplier;
import com.ruoyi.system.mapper.ScmSupplierMapper;
import com.ruoyi.system.service.IScmSupplierService;

/**
 * 供应商Service业务层处理
 */
@Service
public class ScmSupplierServiceImpl implements IScmSupplierService
{
    @Autowired
    private ScmSupplierMapper supplierMapper;

    @Override
    public List<ScmSupplier> selectScmSupplierList(ScmSupplier supplier)
    {
        return supplierMapper.selectScmSupplierList(supplier);
    }

    @Override
    public List<ScmSupplier> selectScmSupplierAll()
    {
        return supplierMapper.selectScmSupplierAll();
    }

    @Override
    public ScmSupplier selectScmSupplierById(Long supplierId)
    {
        return supplierMapper.selectScmSupplierById(supplierId);
    }

    @Override
    public int insertScmSupplier(ScmSupplier supplier)
    {
        checkSupplierCodeUnique(supplier);
        return supplierMapper.insertScmSupplier(supplier);
    }

    @Override
    public int updateScmSupplier(ScmSupplier supplier)
    {
        checkSupplierCodeUnique(supplier);
        return supplierMapper.updateScmSupplier(supplier);
    }

    @Override
    public int deleteScmSupplierByIds(Long[] supplierIds)
    {
        return supplierMapper.deleteScmSupplierByIds(supplierIds);
    }

    private void checkSupplierCodeUnique(ScmSupplier supplier)
    {
        if (StringUtils.isEmpty(supplier.getSupplierCode()))
        {
            return;
        }
        ScmSupplier exists = supplierMapper.selectScmSupplierByCode(supplier.getSupplierCode());
        Long supplierId = supplier.getSupplierId() == null ? -1L : supplier.getSupplierId();
        if (exists != null && !exists.getSupplierId().equals(supplierId))
        {
            throw new ServiceException("供应商编码已存在");
        }
    }
}
