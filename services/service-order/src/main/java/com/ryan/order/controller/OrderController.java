package com.ryan.order.controller;

import com.ryan.order.OrderVo;
import com.ryan.product.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class OrderController {

    @Autowired
    LoadBalancerClient loadBalancerClient;

    @Autowired
    RestTemplate restTemplate;


    @GetMapping("/order")
    public OrderVo createOrderAnnotation(String productId) {
        // This method would typically handle order creation logic
        // For now, it is just a placeholder
        String url = "http://server-product/product";
        ProductVO forObject = restTemplate.getForObject(url, ProductVO.class);

        return new OrderVo(
                1L, // Order ID
                123L, // User ID
                forObject,
                99.99 // Total Price
        );

    }
//
//    @GetMapping("/ordera")
//    public OrderVo createOrder(String productId) {
//        // This method would typically handle order creation logic
//        // For now, it is just a placeholder
//        ServiceInstance choose = loadBalancerClient.choose("server-product");
//        ProductVO forObject = restTemplate.getForObject("http://" + choose.getHost() + ":" + choose.getPort() + "/product", ProductVO.class);
//
//
//        return new OrderVo(
//                1L, // Order ID
//                123L, // User ID
//                forObject,
//                99.99 // Total Price
//        );
//
//    }

}
