package com.jsh.freshProduce.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jsh.freshProduce.entity.Product;
import com.jsh.freshProduce.service.IProductService;
import com.jsh.freshProduce.utils.AjaxJson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 商品表 前端控制器
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    IProductService productService;

    /**
     * 首页轮播图，获取随机3个商品
     */
    @GetMapping("/index3")
    public AjaxJson index3() {
        return AjaxJson.getSuccessData(productService.list(new QueryWrapper<Product>().eq("status", 1).orderByDesc("rand()").last("limit 3")));
    }
    /**
     * 获取随机6个商品用于首页展示
     */
    @GetMapping("/index6")
    public AjaxJson index6() {
        return AjaxJson.getSuccessData(productService.list(new QueryWrapper<Product>().eq("status", 1).orderByDesc("rand()").last("limit 6")));
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/info")
    public AjaxJson info(@RequestParam String id) {
        return AjaxJson.getSuccessData(productService.getById(id));
    }



    /**
     * 增删改查
     */
    @GetMapping("/list")
    public AjaxJson list() {
        return AjaxJson.getSuccessData(productService.list());
    }
    
    @PostMapping("/add")
    public AjaxJson add(@RequestBody Product product) {
        return productService.save(product) ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
    }
    
    @PostMapping("/update")
    public AjaxJson update(@RequestBody Product product) {
        return productService.updateById(product) ? AjaxJson.getSuccess("修改成功") : AjaxJson.getError("修改失败");
    }
    
    @PostMapping("/delete")
    public AjaxJson delete(@RequestParam String id) {
        return productService.removeById(id) ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }

}