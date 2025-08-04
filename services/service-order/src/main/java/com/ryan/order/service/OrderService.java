package com.ryan.order.service;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.ryan.order.OrderVo;
import com.ryan.order.feign.ProductFeignClient;
import com.ryan.product.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @Autowired
    ProductFeignClient productFeignClient;

    @SentinelResource(value = "createOrderAnnotation", blockHandler = "createOrderBlockHandler")
    public OrderVo createOrderAnnotation(Long productId) {
        // This method would typically handle order creation logic
        // For now, it is just a placeholder
        ProductVO forObject;
        Entry entry = null;
        try {
            entry = SphU.entry("remote call");
            forObject = productFeignClient.getProduct(productId);
        } catch (BlockException e) {
            System.out.println("Blocked by Sentinel: " + e.getMessage());
            throw new RuntimeException("Blocked by Sentinel: " + e.getMessage(), e);
        } finally {
            if (entry != null) {
                entry.exit();
            }
        }
        return new OrderVo(
                1L, // Order ID
                123L, // User ID
                forObject,
                99.99 // Total Price
        );

    }

    public OrderVo createOrderBlockHandler(Long productId, BlockException e) {
        return
                new OrderVo(
                        null, // Order ID
                        null, // User ID
                        null, // ProductVO
                        0.0 // Total Price
                );

    }

}
