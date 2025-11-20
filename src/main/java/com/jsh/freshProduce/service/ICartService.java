package com.jsh.freshProduce.service;

import com.jsh.freshProduce.entity.Cart;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jsh.freshProduce.utils.AjaxJson;

/**
 * <p>
 * 购物车表 服务类
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
public interface ICartService extends IService<Cart> {

    AjaxJson getCart();

    AjaxJson addCart(Integer productId);

    AjaxJson reduceCart(Integer productId);

    AjaxJson deleteCart(Integer productId);
}
