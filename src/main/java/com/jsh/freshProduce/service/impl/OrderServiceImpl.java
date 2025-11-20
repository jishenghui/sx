package com.jsh.freshProduce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jsh.freshProduce.entity.Order;
import com.jsh.freshProduce.entity.OrderItem;
import com.jsh.freshProduce.entity.Product;
import com.jsh.freshProduce.mapper.OrderMapper;
import com.jsh.freshProduce.service.IOrderItemService;
import com.jsh.freshProduce.service.IOrderService;
import com.jsh.freshProduce.service.IProductService;
import com.jsh.freshProduce.utils.AjaxJson;
import com.jsh.freshProduce.utils.UserContext;
import com.jsh.freshProduce.vo.UserVO;
import com.jsh.freshProduce.vo.orderVo;
import com.jsh.freshProduce.vo.productVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements IOrderService {

    @Autowired
    IOrderItemService orderItemService;
    @Autowired
    IProductService productService;

    // TODO 应该开启事务注解的
    @Transactional(rollbackFor = Exception.class)
    @Override
    public AjaxJson init(List<productVo> products) {
        System.out.println(products);
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Product> productList = new ArrayList<>();
        // 校验商品正确性
        for (productVo product : products) {
            Product byId = productService.getById(product.getProductId());
            if (byId == null) {
                return AjaxJson.getError("商品不存在");
            }
            if (byId.getStock() < product.getNum()) {
                return AjaxJson.getError("商品库存不足");
            }
            if (byId.getStatus() == 0) {
                return AjaxJson.getError("商品已下架");
            }
            productList.add(byId);
            totalAmount = totalAmount.add(byId.getPrice().multiply(new BigDecimal(product.getNum())));
        }
        // 线程对象中获取用户
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) return AjaxJson.getNotLogin();
        // 创建订单
        Order order = new Order();
        order.setUserId(currentUser.getUserId());
        order.setTotalAmount(totalAmount);
        order.setStatus("待支付");
        boolean save = this.save(order);
        if (!save) return AjaxJson.getError("创建订单失败");
        orderVo vo = new orderVo();
        vo.setOrderId(order.getOrderId());
        vo.setUserId(order.getUserId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setOrderItemVoList(new ArrayList<>());
        System.out.println(productList);
        // 依据商品创建订单子项
        for (int i = 0; i < productList.size(); i++) {
            Product product = productList.get(i);
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getOrderId());
            orderItem.setProductId(product.getProductId());
            orderItem.setQuantity(products.get(i).getNum());
            orderItem.setItemPrice(product.getPrice());
            boolean save1 = orderItemService.save(orderItem);
            if (!save1) return AjaxJson.getError("创建订单子项失败");
            orderVo.orderItemVo orderItemVo = new orderVo.orderItemVo();
            orderItemVo.setProductId(product.getProductId());
            orderItemVo.setProductName(product.getProductName());
            orderItemVo.setPrice(product.getPrice());
            orderItemVo.setImageUrl(product.getImageUrl());
            orderItemVo.setQuantity(orderItem.getQuantity());
            orderItemVo.setTotalPrice(orderItem.getItemPrice().multiply(new BigDecimal(orderItem.getQuantity())));
            vo.getOrderItemVoList().add(orderItemVo);
        }
        return AjaxJson.getSuccessData(vo);
    }

    @Override
    public AjaxJson paySuccess(String orderId) {
        Order byId = this.getById(orderId);
        if (byId == null) return AjaxJson.getError("订单不存在");
        if (!byId.getStatus().equals("待支付")) return AjaxJson.getError("订单状态错误");
        byId.setStatus("待发货");
        boolean update = this.updateById(byId);
        return update ? AjaxJson.getSuccess("支付成功") : AjaxJson.getError("支付失败");
    }

    @Override
    public AjaxJson getPersonalOrder() {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) return AjaxJson.getNotLogin();
        List<Order> list = this.list(new QueryWrapper<Order>().eq("user_id", currentUser.getUserId()));
        List<orderVo> voList = new ArrayList<>();
        for (Order order : list) {
            orderVo vo = buildOrderVo(order);
            voList.add(vo);
        }
        return AjaxJson.getSuccessData(voList);

    }

    private orderVo buildOrderVo(Order order) {
        orderVo vo = new orderVo();
        vo.setOrderId(order.getOrderId());
        vo.setUserId(order.getUserId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setOrderItemVoList(new ArrayList<>());
        List<OrderItem> orderItemList = orderItemService.list(new QueryWrapper<OrderItem>().eq("order_id", order.getOrderId()));
        for (OrderItem orderItem : orderItemList) {
            orderVo.orderItemVo orderItemVo = new orderVo.orderItemVo();
            orderItemVo.setProductId(orderItem.getProductId());
            Product byId = productService.getById(orderItem.getProductId());
            orderItemVo.setProductName(byId.getProductName());
            orderItemVo.setPrice(orderItem.getItemPrice());
            orderItemVo.setImageUrl(byId.getImageUrl());
            orderItemVo.setQuantity(orderItem.getQuantity());
            orderItemVo.setTotalPrice(orderItem.getItemPrice().multiply(new BigDecimal(orderItem.getQuantity())));
            vo.getOrderItemVoList().add(orderItemVo);
        }
        return vo;
    }

    @Override
    public AjaxJson getByOrderId(Integer orderId) {
        Order order = this.getById(orderId);
        orderVo vo = buildOrderVo(order);
        return AjaxJson.getSuccessData(vo);

    }
}
