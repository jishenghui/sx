package com.jsh.freshProduce.service;

import com.jsh.freshProduce.entity.Order;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jsh.freshProduce.entity.Product;
import com.jsh.freshProduce.utils.AjaxJson;
import com.jsh.freshProduce.vo.productVo;

import java.util.List;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
public interface IOrderService extends IService<Order> {

    AjaxJson init(List<productVo> products);

    AjaxJson paySuccess(String orderId);

    AjaxJson getPersonalOrder();

    AjaxJson getByOrderId(Integer orderId);
}
