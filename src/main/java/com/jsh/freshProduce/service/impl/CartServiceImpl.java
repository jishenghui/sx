package com.jsh.freshProduce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jsh.freshProduce.entity.Cart;
import com.jsh.freshProduce.entity.Product;
import com.jsh.freshProduce.entity.User;
import com.jsh.freshProduce.mapper.CartMapper;
import com.jsh.freshProduce.service.ICartService;
import com.jsh.freshProduce.service.IProductService;
import com.jsh.freshProduce.service.IUserService;
import com.jsh.freshProduce.utils.AjaxJson;
import com.jsh.freshProduce.utils.UserContext;
import com.jsh.freshProduce.vo.UserVO;
import com.jsh.freshProduce.vo.cartProductVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 购物车表 服务实现类
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements ICartService {

    @Autowired
    IUserService userService;

    @Autowired
    IProductService productService;

    @Override
    public AjaxJson getCart() {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) return AjaxJson.getNotLogin();
        User byId = userService.getById(currentUser.getUserId());
        List<Cart> userId = this.list(new QueryWrapper<Cart>().eq("user_id", byId.getUserId()));
        cartProductVo vo= new cartProductVo();
        vo.setProductCartVoList(new ArrayList<>());
        for (Cart cart : userId) {
            cartProductVo.productCartVo productCartVo = new cartProductVo.productCartVo();
            productCartVo.setProductId(cart.getProductId());
            Product byId1 = productService.getById(cart.getProductId());
            productCartVo.setProductName(byId1.getProductName());
            productCartVo.setPrice(byId1.getPrice());
            productCartVo.setImageUrl(byId1.getImageUrl());
            productCartVo.setQuantity(cart.getQuantity());
            productCartVo.setTotalPrice(byId1.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            vo.getProductCartVoList().add(productCartVo);
        }
        vo.setUserId(byId.getUserId());

        return AjaxJson.getSuccessData(vo);
    }

    @Override
    public AjaxJson addCart(Integer productId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) return AjaxJson.getNotLogin();
        User byId = userService.getById(currentUser.getUserId());
        Product byId1 = productService.getById(productId);
        if (byId1 == null) return AjaxJson.getError("商品不存在");
        Cart one = this.getOne(new QueryWrapper<Cart>().eq("user_id", byId.getUserId()).eq("product_id", productId));
        if (one != null) {
            one.setQuantity(one.getQuantity() + 1);
            return this.updateById(one) ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
        }
        Cart cart = new Cart();
        cart.setUserId(byId.getUserId());
        cart.setProductId(productId);
        cart.setQuantity(1);
        return this.save(cart) ? AjaxJson.getSuccess("添加成功") : AjaxJson.getError("添加失败");
    }

    @Override
    public AjaxJson reduceCart(Integer productId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) return AjaxJson.getNotLogin();
        User byId = userService.getById(currentUser.getUserId());
        Product byId1 = productService.getById(productId);
        if (byId1 == null) return AjaxJson.getError("商品不存在");
        Cart one = this.getOne(new QueryWrapper<Cart>().eq("user_id", byId.getUserId()).eq("product_id", productId));
        if (one == null) return AjaxJson.getError("购物车不存在");
        if (one.getQuantity() == 1) {
            return this.removeById(one) ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
        } else if (one.getQuantity() <= 0) {
            this.removeById(one);
            return AjaxJson.getError("购物车数量不能小于0");
        } else {
            one.setQuantity(one.getQuantity() - 1);
            return this.updateById(one) ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
        }
    }

    @Override
    public AjaxJson deleteCart(Integer productId) {
        UserVO currentUser = UserContext.getCurrentUser();
        if (currentUser == null) return AjaxJson.getNotLogin();
        User byId = userService.getById(currentUser.getUserId());
        Product byId1 = productService.getById(productId);
        if (byId1 == null) return AjaxJson.getError("商品不存在");
        Cart one = this.getOne(new QueryWrapper<Cart>().eq("user_id", byId.getUserId()).eq("product_id", productId));
        if (one == null) return AjaxJson.getError("购物车不存在");
        return this.removeById(one) ? AjaxJson.getSuccess("删除成功") : AjaxJson.getError("删除失败");
    }
}
