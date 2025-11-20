package com.jsh.freshProduce.controller;


import com.jsh.freshProduce.entity.Order;
import com.jsh.freshProduce.entity.Product;
import com.jsh.freshProduce.service.IOrderService;
import com.jsh.freshProduce.utils.AjaxJson;
import com.jsh.freshProduce.vo.productVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 订单表 前端控制器
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    IOrderService orderService;

    /**
     * 初始化创建订单
     */
    @PostMapping("/init")
    public AjaxJson init(@RequestBody List<productVo> products) {
        return orderService.init(products);

    }

    /**
     * 支付成功响应，修改订单状态
     */
    @PostMapping("/paySuccess")
    public AjaxJson paySuccess(@RequestParam String orderId) {
        return orderService.paySuccess(orderId);
    }

    /**
     * 获取个人订单数据
     */
    @GetMapping("/getPersonalOrder")
    public AjaxJson getPersonalOrder() {
        return orderService.getPersonalOrder();
    }

    @GetMapping("/getByOrderId")
    public AjaxJson getByOrderId(@RequestParam Integer orderId) {
        System.out.println("获取订单数据：orderId：：：："+orderId);
        return orderService.getByOrderId(orderId);
    }

    /**
     * 增删改查
     */
    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(orderService.list());
    }

    @PostMapping("/add")
    public AjaxJson add(@RequestBody Order order) {
        return orderService.save(order) ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
    }

    @PostMapping("/update")
    public AjaxJson update(@RequestBody Order order) {
        return orderService.updateById(order) ? AjaxJson.getSuccess("修改成功") : AjaxJson.getError("修改失败");
    }

    @PostMapping("/delete")
    public AjaxJson delete(@RequestParam String id) {
        return orderService.removeById(id) ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }

}