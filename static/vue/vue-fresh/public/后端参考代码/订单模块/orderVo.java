package com.jsh.freshProduce.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: orderVo
 * @Author 纪圣辉
 * @Package com.jsh.freshProduce.vo
 * @Date 2025/11/19 19:49
 * @description:
 */
@Data
public class orderVo {
    private Integer orderId;

    /**
     * 下单用户（关联用户表）
     */
    private Integer userId;

    /**
     * 订单总金额（元）
     */
    private BigDecimal totalAmount;

    private List<orderItemVo> orderItemVoList;

    @Data
    public static class orderItemVo {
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
