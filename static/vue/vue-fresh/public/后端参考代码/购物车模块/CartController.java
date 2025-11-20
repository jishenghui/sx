package com.jsh.freshProduce.controller;


import com.jsh.freshProduce.entity.Cart;
import com.jsh.freshProduce.service.ICartService;
import com.jsh.freshProduce.utils.AjaxJson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 购物车表 前端控制器
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    ICartService cartService;

    /**
     * 获取本人的购物车
     */
    @GetMapping("/getCart")
    public AjaxJson getCart() {
        return cartService.getCart();
    }

    /**
     * 添加购物车
     */
    @PostMapping("/addCart")
    public AjaxJson addCart(@RequestParam Integer productId) {
        return cartService.addCart(productId);
    }

    /**
     * 减少购物车
     */
    @PostMapping("/reduceCart")
    public AjaxJson reduceCart(@RequestParam Integer productId) {
        return cartService.reduceCart(productId);
    }

    /**
     * 删除购物车
     */
    @PostMapping("/deleteCart")
    public AjaxJson deleteCart(@RequestParam Integer productId) {
        return cartService.deleteCart(productId);
    }


    /**
     * 增删改查
     */
    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(cartService.list());
    }
    
    @PostMapping("/add")
    public AjaxJson add(@RequestBody Cart cart) {
        return cartService.save(cart) ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
    }
    
    @PostMapping("/update")
    public AjaxJson update(@RequestBody Cart cart) {
        return cartService.updateById(cart) ? AjaxJson.getSuccess("修改成功") : AjaxJson.getError("修改失败");
    }
    
    @PostMapping("/delete")
    public AjaxJson delete(@RequestParam String id) {
        return cartService.removeById(id) ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }

}