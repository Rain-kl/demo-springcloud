package com.ryan.order.controller;

import com.ryan.order.OrderVo;
import com.ryan.order.feign.ProductFeignClient;
import com.ryan.order.properties.OrderProperties;
import com.ryan.product.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RefreshScope //开启自动刷新
@RestController
public class OrderController {

    @Autowired
    LoadBalancerClient loadBalancerClient;

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    OrderProperties orderProperties;

    @Autowired
    ProductFeignClient productFeignClient;


    @GetMapping("/order")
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

    @GetMapping("/config")
    public String getConfig() {
        return "Order Service Timeout: " + orderProperties.getTimeout();
    }
}
