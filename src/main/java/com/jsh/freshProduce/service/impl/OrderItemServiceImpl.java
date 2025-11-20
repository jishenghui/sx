package com.jsh.freshProduce.service.impl;

import com.jsh.freshProduce.entity.OrderItem;
import com.jsh.freshProduce.mapper.OrderItemMapper;
import com.jsh.freshProduce.service.IOrderItemService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 订单子项表 服务实现类
 * </p>
 *
 * @author jsh
 * @since 2025-11-18
 */
@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements IOrderItemService {

}
