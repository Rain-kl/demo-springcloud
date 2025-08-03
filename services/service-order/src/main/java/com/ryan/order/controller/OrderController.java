package com.ryan.order.controller;

import com.ryan.order.OrderVo;
import com.ryan.product.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
public class OrderController {

    @Autowired
    DiscoveryClient discoveryClient;

    @Autowired
    RestTemplate restTemplate;

    @GetMapping("/order")
    public OrderVo createOrder(String productId) {
        // This method would typically handle order creation logic
        // For now, it is just a placeholder
        List<ServiceInstance> instances = discoveryClient.getInstances("server-product");
        ServiceInstance serviceInstance = instances.get(0);

        ProductVO forObject = restTemplate.getForObject("http://" + serviceInstance.getHost() + ":" + serviceInstance.getPort() + "/product", ProductVO.class);


        return new OrderVo(
                1L, // Order ID
                123L, // User ID
                forObject,
                99.99 // Total Price
        );

    }
}
