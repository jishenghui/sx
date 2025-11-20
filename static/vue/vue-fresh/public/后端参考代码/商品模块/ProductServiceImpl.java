package com.jsh.freshProduce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jsh.freshProduce.entity.Product;
import com.jsh.freshProduce.mapper.ProductMapper;
import com.jsh.freshProduce.service.IProductService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jsh.freshProduce.utils.AjaxJson;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 商品表 服务实现类
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {

}
