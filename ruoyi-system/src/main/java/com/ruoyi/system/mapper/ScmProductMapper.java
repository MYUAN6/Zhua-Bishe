package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.ScmProduct;

/**
 * 商品SKUMapper接口
 */
public interface ScmProductMapper
{
    public List<ScmProduct> selectScmProductList(ScmProduct product);

    public List<ScmProduct> selectScmProductAll();

    public ScmProduct selectScmProductById(Long productId);

    public ScmProduct selectScmProductBySkuCode(String skuCode);

    public int insertScmProduct(ScmProduct product);

    public int updateScmProduct(ScmProduct product);

    public int deleteScmProductByIds(Long[] productIds);
}
