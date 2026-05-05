package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.ScmProduct;
import com.ruoyi.system.mapper.ScmProductMapper;
import com.ruoyi.system.service.IScmProductService;

/**
 * 商品SKUService业务层处理
 */
@Service
public class ScmProductServiceImpl implements IScmProductService
{
    @Autowired
    private ScmProductMapper productMapper;

    @Override
    public List<ScmProduct> selectScmProductList(ScmProduct product)
    {
        return productMapper.selectScmProductList(product);
    }

    @Override
    public List<ScmProduct> selectScmProductAll()
    {
        return productMapper.selectScmProductAll();
    }

    @Override
    public ScmProduct selectScmProductById(Long productId)
    {
        return productMapper.selectScmProductById(productId);
    }

    @Override
    public int insertScmProduct(ScmProduct product)
    {
        checkSkuCodeUnique(product);
        return productMapper.insertScmProduct(product);
    }

    @Override
    public int updateScmProduct(ScmProduct product)
    {
        checkSkuCodeUnique(product);
        return productMapper.updateScmProduct(product);
    }

    @Override
    public int deleteScmProductByIds(Long[] productIds)
    {
        return productMapper.deleteScmProductByIds(productIds);
    }

    private void checkSkuCodeUnique(ScmProduct product)
    {
        if (StringUtils.isEmpty(product.getSkuCode()))
        {
            return;
        }
        ScmProduct exists = productMapper.selectScmProductBySkuCode(product.getSkuCode());
        Long productId = product.getProductId() == null ? -1L : product.getProductId();
        if (exists != null && !exists.getProductId().equals(productId))
        {
            throw new ServiceException("SKU编码已存在");
        }
    }
}
