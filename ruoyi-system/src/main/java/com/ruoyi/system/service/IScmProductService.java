package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.ScmProduct;

public interface IScmProductService
{
    public List<ScmProduct> selectScmProductList(ScmProduct product);

    public List<ScmProduct> selectScmProductAll();

    public ScmProduct selectScmProductById(Long productId);

    public int insertScmProduct(ScmProduct product);

    public int updateScmProduct(ScmProduct product);

    public int deleteScmProductByIds(Long[] productIds);
}
