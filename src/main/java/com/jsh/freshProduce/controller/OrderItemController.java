package com.jsh.freshProduce.controller;


import com.jsh.freshProduce.entity.OrderItem;
import com.jsh.freshProduce.service.IOrderItemService;
import com.jsh.freshProduce.utils.AjaxJson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 订单子项表 前端控制器
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@RestController
@RequestMapping("/order-item")
public class OrderItemController {

    @Autowired
    IOrderItemService orderItemService;

    /**
     * 增删改查
     */
    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(orderItemService.list());
    }
    
    @PostMapping("/add")
    public AjaxJson add(@RequestBody OrderItem orderItem) {
        return orderItemService.save(orderItem) ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
    }
    
    @PostMapping("/update")
    public AjaxJson update(@RequestBody OrderItem orderItem) {
        return orderItemService.updateById(orderItem) ? AjaxJson.getSuccess("修改成功") : AjaxJson.getError("修改失败");
    }
    
    @PostMapping("/delete")
    public AjaxJson delete(@RequestParam String id) {
        return orderItemService.removeById(id) ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }

}