package com.ryan.order.controller;

import com.ryan.order.OrderVo;
import com.ryan.order.properties.OrderProperties;
import com.ryan.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RefreshScope //开启自动刷新
@RestController
public class OrderController {

    @Autowired
    OrderProperties orderProperties;

    @Autowired
    OrderService orderService;


    @GetMapping("/order")
    public OrderVo createOrderAnnotation(Long productId) {
        return orderService.createOrderAnnotation(productId);
    }

    @GetMapping("/config")
    public String getConfig() {
        return "Order Service Timeout: " + orderProperties.getTimeout();
    }
}
