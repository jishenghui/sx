package com.jsh.freshProduce.entity;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 订单子项表
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("order_item")
public class OrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 子项唯一标识
     */
    @TableId(value = "item_id", type = IdType.AUTO)
    private Integer itemId;

    /**
     * 所属订单（关联订单表）
     */
    private Integer orderId;

    /**
     * 商品（关联商品表）
     */
    private Integer productId;

    /**
     * 购买数量
     */
    private Integer quantity;

    /**
     * 下单时的商品单价（元）
     */
    private BigDecimal itemPrice;


}
