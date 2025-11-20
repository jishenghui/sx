package com.jsh.freshProduce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: cartProductVo
 * @Author 纪圣辉
 * @Package com.jsh.freshProduce.vo
 * @Date 2025/11/19 19:26
 * @description: 购物车商品vo
 */
@Data
public class cartProductVo {
    private List<productCartVo> productCartVoList;
    private Integer userId;
    @Data
    public static class productCartVo {
        /**
         * 商品（关联商品表）
         */
        private Integer productId;

        /**
         * 商品名称
         */
        private String productName;

        /**
         * 商品单价（元）
         */
        private BigDecimal price;

        /**
         * 相对图片地址
         */
        private String imageUrl;

        /**
         * 购买数量
         */
        private Integer quantity;

        /**
         * 商品总价
         */
        private BigDecimal totalPrice;
    }
}
