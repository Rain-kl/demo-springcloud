package com.ryan.order.service;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.ryan.order.OrderVo;
import com.ryan.order.feign.ProductFeignClient;
import com.ryan.product.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @Autowired
    ProductFeignClient productFeignClient;

    @SentinelResource(value = "createOrderAnnotation")
    public OrderVo createOrderAnnotation(Long productId) {
        // This method would typically handle order creation logic
        // For now, it is just a placeholder
        ProductVO forObject = productFeignClient.getProduct(productId);

        return new OrderVo(
                1L, // Order ID
                123L, // User ID
                forObject,
                99.99 // Total Price
        );

    }
}
